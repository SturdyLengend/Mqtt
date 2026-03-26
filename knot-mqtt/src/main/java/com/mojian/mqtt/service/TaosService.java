package com.mojian.mqtt.service;

import com.mojian.mqtt.model.DeviceData;
import com.mojian.mqtt.model.PointData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TDengine 数据服务
 * 提供设备数据插入功能
 */
@Slf4j
@Service
public class TaosService {

    @Autowired
    @Qualifier("taosJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 已创建的表缓存（避免每次都查询网络）
     */
    private static final Set<String> tableCache = ConcurrentHashMap.newKeySet();

    /**
     * 插入设备数据
     * 使用单条 SQL 多值插入，减少网络往返
     */
    public void insertDeviceData(DeviceData deviceData) {
        if (deviceData == null || deviceData.getPoints() == null || deviceData.getPoints().isEmpty()) {
            return;
        }

        long startTime = System.currentTimeMillis();
        String deviceId = deviceData.getDeviceId();
        log.info("[{}] 开始插入数据，测点数：{}", deviceId, deviceData.getPoints().size());
        String deviceName = deviceData.getDeviceName() != null ? deviceData.getDeviceName() : "设备_" + deviceId;
        Long timestamp = deviceData.getTimestamp() != null ? deviceData.getTimestamp() : System.currentTimeMillis();

        // 从 deviceId 中提取数字作为 device_id (BIGINT)
        Long deviceNumericId = extractDeviceNumericId(deviceId);

        // 表名：t_device_{deviceId}
        String tableName = "t_device_" + deviceId;

        try {
            // 确保子表存在（自动创建）
            long createStart = System.currentTimeMillis();
            ensureTableExists(tableName, deviceName, deviceNumericId);
            long createEnd = System.currentTimeMillis();
            log.info("[{}] 表检查/创建耗时：{}ms", deviceId, createEnd - createStart);

            // 构建单条 SQL 多值插入：INSERT INTO table VALUES (...), (...), ...
            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(tableName);
            sql.append(" (ts, point_id, point_name, data_value, quality) VALUES ");

            List<Object> args = new ArrayList<>();
            for (int i = 0; i < deviceData.getPoints().size(); i++) {
                PointData point = deviceData.getPoints().get(i);
                if (i > 0) sql.append(", ");
                sql.append("(?, ?, ?, ?, ?)");
                // 每个测点时间戳错开 1 毫秒，避免 TDengine 覆盖同一时间戳的数据
                args.add(new Timestamp(timestamp + i));
                args.add(point.getPointId());
                args.add(point.getPointName() != null ? point.getPointName() : "");
                args.add(point.getValue() != null ? point.getValue() : 0.0);
                args.add(point.getQuality() != null ? point.getQuality() : 1);
            }

            log.debug("[{}] SQL 长度：{}, 参数数量：{}", deviceId, sql.length(), args.size());

            // 使用 JdbcTemplate 执行单条 SQL（带参数数组）
            long insertStart = System.currentTimeMillis();
            int result = jdbcTemplate.update(sql.toString(), args.toArray());
            long insertEnd = System.currentTimeMillis();
            log.info("[{}] 批量插入耗时：{}ms, 影响行数：{}", deviceId, insertEnd - insertStart, result);
            log.info("[{}] 总耗时：{}ms", deviceId, System.currentTimeMillis() - startTime);

        } catch (Exception e) {
            log.error("插入设备 [{}] 数据失败：{}", deviceId, e.getMessage(), e);
            throw new RuntimeException("插入 TDengine 数据失败", e);
        }
    }

    /**
     * 确保子表存在，不存在则创建
     * 使用缓存避免每次都查询网络
     */
    private void ensureTableExists(String tableName, String deviceName, Long deviceNumericId) {
        // 先检查缓存
        if (tableCache.contains(tableName)) {
            return;
        }

        // 尝试创建表（如果不存在）
        try {
            // device_id 是 BIGINT 类型，不能用引号包裹；device_name 是 BINARY 类型，需要用单引号
            String createSql = String.format(
                "CREATE TABLE IF NOT EXISTS %s USING st_device_data TAGS (%d, '%s')",
                tableName,
                deviceNumericId,
                deviceName.replace("'", "''")
            );
            jdbcTemplate.execute(createSql);
            tableCache.add(tableName);
            log.info("创建子表：{}", tableName);
        } catch (Exception createEx) {
            // 忽略已存在的错误
            if (createEx.getMessage() != null &&
                (createEx.getMessage().contains("already exists") || createEx.getMessage().contains("Table already exists"))) {
                tableCache.add(tableName);
                log.debug("表 {} 已存在（并发创建）", tableName);
            } else {
                log.error("创建子表 {} 失败：{}", tableName, createEx.getMessage());
                throw createEx;
            }
        }
    }

    /**
     * 设置 JdbcTemplate（用于测试）
     */
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 从 deviceId 中提取数字 ID
     * 支持格式："device_001" -> 1, "device_123" -> 123, "001" -> 1, "deviceabc" -> 尝试解析全部数字
     */
    private Long extractDeviceNumericId(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            return 0L;
        }

        // 尝试提取字符串中的数字部分
        String numericPart = deviceId.replaceAll("[^0-9]", "");

        if (numericPart.isEmpty()) {
            // 如果没有数字，返回 0
            log.warn("deviceId [{}] 不包含数字，使用默认值 0", deviceId);
            return 0L;
        }

        try {
            return Long.parseLong(numericPart);
        } catch (NumberFormatException e) {
            log.warn("deviceId [{}] 解析失败，使用默认值 0", deviceId);
            return 0L;
        }
    }
}
