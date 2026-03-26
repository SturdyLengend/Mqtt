package com.mojian.mqtt.consumer;

import com.alibaba.fastjson2.JSON;
import com.mojian.mqtt.model.DeviceData;
import com.mojian.mqtt.service.TaosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * MQTT 消息消费者
 * 接收 MQTT 消息，解析 JSON，异步写入 TDengine
 */
@Slf4j
@Component
public class MqttMessageConsumer implements MessageHandler {

    private final TaosService taosService;
    private final ThreadPoolTaskExecutor taskExecutor;

    /**
     * 消息去重缓存：key = deviceId_timestamp, value = 处理时间
     * 用于过滤 3 秒内的重复消息
     */
    private static final Set<String> PROCESSED_MESSAGES = ConcurrentHashMap.newKeySet();

    @Autowired
    public MqttMessageConsumer(TaosService taosService, ThreadPoolTaskExecutor taskExecutor) {
        this.taosService = taosService;
        this.taskExecutor = taskExecutor;
        // 每 10 秒清理一次过期缓存
        CompletableFuture.runAsync(() -> {
            while (true) {
                try {
                    TimeUnit.SECONDS.sleep(10);
                    PROCESSED_MESSAGES.clear();
                    log.debug("已清理消息去重缓存");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    /**
     * 处理 MQTT 消息 - 异步写入 TDengine
     */
    @Override
    public void handleMessage(Message<?> message) throws MessagingException {
        try {
            Object payloadObj = message.getPayload();
            String payload;

            if (payloadObj instanceof byte[]) {
                payload = new String((byte[]) payloadObj, StandardCharsets.UTF_8);
            } else {
                payload = payloadObj.toString();
            }

            log.debug("收到 MQTT 消息：{}", payload);

            DeviceData deviceData = JSON.parseObject(payload, DeviceData.class);

            if (deviceData == null || deviceData.getDeviceId() == null) {
                log.warn("无效的 MQTT 消息：{}", payload);
                return;
            }

            // 消息去重：deviceId + timestamp 作为唯一键
            String messageKey = deviceData.getDeviceId() + "_" + deviceData.getTimestamp();
            if (!PROCESSED_MESSAGES.add(messageKey)) {
                log.debug("消息已处理，跳过：{}", messageKey);
                return;
            }

            // 异步写入 TDengine
            log.info("收到设备 [{}] 数据，测点数：{}，提交异步写入",
                deviceData.getDeviceId(),
                deviceData.getPoints() != null ? deviceData.getPoints().size() : 0);

            // 使用配置的线程池执行异步写入
            taskExecutor.execute(() -> {
                try {
                    long start = System.currentTimeMillis();
                    taosService.insertDeviceData(deviceData);
                    long cost = System.currentTimeMillis() - start;
                    log.info("设备 [{}] 数据写入成功，测点数：{}，耗时：{}ms",
                        deviceData.getDeviceId(),
                        deviceData.getPoints().size(),
                        cost);
                } catch (Exception e) {
                    log.error("设备 [{}] 数据写入失败：{}", deviceData.getDeviceId(), e.getMessage(), e);
                }
            });

        } catch (Exception e) {
            log.error("处理 MQTT 消息失败", e);
        }
    }
}
