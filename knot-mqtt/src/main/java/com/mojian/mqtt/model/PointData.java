package com.mojian.mqtt.model;

import lombok.Data;
import java.io.Serializable;

/**
 * 测点数据 DTO
 */
@Data
public class PointData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 测点 ID
     */
    private Integer pointId;

    /**
     * 测点名称
     */
    private String pointName;

    /**
     * 测点值
     */
    private Double value;

    /**
     * 数据质量 (0:异常，1:正常)
     */
    private Byte quality;
}
