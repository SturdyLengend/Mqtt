package com.mojian.mqtt.service;

/**
 * MQTT 服务接口
 */
public interface MqttService {

    /**
     * 发布消息到指定 Topic
     * @param topic 主题
     * @param payload 消息内容
     */
    void publish(String topic, String payload);

    /**
     * 发布消息到默认 Topic
     * @param payload 消息内容
     */
    void publish(String payload);
}
