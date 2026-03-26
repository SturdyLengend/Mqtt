package com.mojian.mqtt.model;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 设备数据 DTO
 * 对应 MQTT 消息体 JSON 格式
 */
@Data
public class DeviceData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备 ID
     */
    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 时间戳（毫秒）
     */
    private Long timestamp;

    /**
     * 测点数据列表
     */
    private List<PointData> points;
}
