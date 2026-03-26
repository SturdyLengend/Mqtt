package com.mojian.mqtt.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MQTT 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {

    /**
     * MQTT Broker 地址
     */
    private String brokerUrl = "tcp://47.98.176.229:1883";

    /**
     * 客户端 ID 前缀
     */
    private String clientIdPrefix = "iems-client-";

    /**
     * 用户名
     */
    private String username = "jw";

    /**
     * 密码
     */
    private String password = "123456";

    /**
     * 订阅的 Topic
     */
    private String topic = "/device/+/data";

    /**
     * QoS 服务质量 (0,1,2)
     */
    private int qos = 1;

    /**
     * 连接超时时间 (秒)
     */
    private int connectionTimeout = 30;

    /**
     * 心跳间隔 (秒)
     */
    private int keepAliveInterval = 60;

    /**
     * 是否自动重连
     */
    private boolean automaticReconnect = true;

    /**
     * 是否清除会话
     */
    private boolean cleanSession = false;

    /**
     * 批量写入大小
     */
    private int batchSize = 1000;

    /**
     * 批量写入间隔 (毫秒)
     */
    private int batchIntervalMs = 500;
}
