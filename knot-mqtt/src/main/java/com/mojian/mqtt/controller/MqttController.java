package com.mojian.mqtt.controller;

import com.mojian.mqtt.consumer.MqttMessageConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * MQTT 监控接口
 */
@Slf4j
@RestController
@RequestMapping("/mqtt")
@RequiredArgsConstructor
public class MqttController {

    private final MqttMessageConsumer messageConsumer;

    /**
     * 查看 MQTT 连接状态和队列积压
//     */
//    @GetMapping("/status")
//    public ResponseEntity<Map<String, Object>> getStatus() {
//        Map<String, Object> result = new HashMap<>();
//        result.put("queueSize", messageConsumer.getQueueSize());
//        result.put("status", "running");
//        return ResponseEntity.ok(result);
//    }
}
