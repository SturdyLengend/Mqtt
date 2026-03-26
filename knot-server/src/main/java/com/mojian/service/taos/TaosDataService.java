package com.mojian.service.taos;

import com.baomidou.dynamic.datasource.annotation.DS;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * TAOS数据库数据操作服务
 * 提供TAOS表数据的插入、查询等操作
 */
@Slf4j
@Service
public class TaosDataService {

    @Autowired
    @Qualifier("taosJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 批量插入遥测数据
     * 使用超级表st_ems_point_yc
     */
    public void insertYCData(Long pointId, Long stationId, Long deviceId,
                           String pointName, String unit, List<YCData> dataList) {

        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        String tableName = "t_yc_point_" + pointId + "_" + deviceId;

        try {
            // 先创建基于超级表的子表
            createChildTableIfNotExists(tableName, "st_ems_point_yc",
                pointId, stationId, deviceId, pointName, unit);

            // 执行批量插入
            String sql = "INSERT INTO " + tableName + " (ts, value, quality, reserved) VALUES (?, ?, ?, ?)";

            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    YCData data = dataList.get(i);
                    ps.setTimestamp(1, new Timestamp(data.getTimestamp()));
                    ps.setDouble(2, data.getValue());
                    ps.setByte(3, data.getQuality());
                    ps.setDouble(4, data.getReserved());
                }

                @Override
                public int getBatchSize() {
                    return dataList.size();
                }
            });

            log.info("成功插入{}条遥测数据到表{}", dataList.size(), tableName);

        } catch (Exception e) {
            log.error("插入遥测数据失败: {}", e.getMessage(), e);
            throw new RuntimeException("插入遥测数据失败", e);
        }
    }

    /**
     * 批量插入遥信数据
     * 使用超级表st_ems_point_yx
     */
    public void insertYXData(Long pointId, Long stationId, Long deviceId,
                           String pointName, List<YXData> dataList) {

        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        String tableName = "t_yx_point_" + pointId + "_" + deviceId;

        try {
            // 先创建基于超级表的子表
            createChildTableIfNotExists(tableName, "st_ems_point_yx",
                pointId, stationId, deviceId, pointName, null);

            // 执行批量插入
            String sql = "INSERT INTO " + tableName + " (ts, value, quality, reserved) VALUES (?, ?, ?, ?)";

            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    YXData data = dataList.get(i);
                    ps.setTimestamp(1, new Timestamp(data.getTimestamp()));
                    ps.setShort(2, data.getValue());
                    ps.setByte(3, data.getQuality());
                    ps.setDouble(4, data.getReserved());
                }

                @Override
                public int getBatchSize() {
                    return dataList.size();
                }
            });

            log.info("成功插入{}条遥信数据到表{}", dataList.size(), tableName);

        } catch (Exception e) {
            log.error("插入遥信数据失败: {}", e.getMessage(), e);
            throw new RuntimeException("插入遥信数据失败", e);
        }
    }

    /**
     * 创建基于超级表的子表
     */
    private void createChildTableIfNotExists(String tableName, String stTableName,
                                           Long pointId, Long stationId, Long deviceId,
                                           String pointName, String unit) {
        try {
            String createSql = String.format(
                "CREATE TABLE IF NOT EXISTS %s USING %s TAGS (%d, %d, %d, '%s",
                tableName, stTableName, pointId, stationId, deviceId, pointName
            );

            if (unit != null) {
                createSql += ", '" + unit + "')";
            } else {
                createSql += "', '')";
            }

            jdbcTemplate.execute(createSql);
            log.debug("成功创建或确认子表:{}", tableName);

        } catch (Exception e) {
            // 如果表已存在会报错，忽略此类错误
            if (e.getMessage() == null || !e.getMessage().contains("already exists")) {
                log.error("创建子表失败: {}", tableName, e);
                throw new RuntimeException("创建子表失败" + tableName, e);
            }
        }
    }

    /**
     * 查询最近N分钟的遥测数据
     */
    @DS("taos")
    public List<YCData> getRecentYCData(Long pointId, Long deviceId, int minutes) {
        String tableName = "t_yc_point_" + pointId + "_" + deviceId;
        String sql = "SELECT ts, value, quality, reserved FROM " + tableName +
                    " WHERE ts >= NOW - " + minutes + "m ORDER BY ts DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            YCData data = new YCData();
            data.setTimestamp(rs.getTimestamp(1).getTime());
            data.setValue(rs.getDouble(2));
            data.setQuality(rs.getByte(3));
            data.setReserved(rs.getDouble(4));
            return data;
        });
    }

    /**
     * 遥测数据实体类
     */
    public static class YCData {
        private long timestamp;
        private double value;
        private byte quality;
        private double reserved;

        // getters and setters
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
        public double getValue() { return value; }
        public void setValue(double value) { this.value = value; }
        public byte getQuality() { return quality; }
        public void setQuality(byte quality) { this.quality = quality; }
        public double getReserved() { return reserved; }
        public void setReserved(double reserved) { this.reserved = reserved; }
    }

    /**
     * 遥信数据实体类
     */
    public static class YXData {
        private long timestamp;
        private short value;
        private byte quality;
        private double reserved;

        // getters and setters
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
        public short getValue() { return value; }
        public void setValue(short value) { this.value = value; }
        public byte getQuality() { return quality; }
        public void setQuality(byte quality) { this.quality = quality; }
        public double getReserved() { return reserved; }
        public void setReserved(double reserved) { this.reserved = reserved; }
    }

    /**
     * 测试TAOS连接
     */
    public boolean testConnection() {
        try {
            jdbcTemplate.execute("SELECT 1");
            log.info("TAOS数据库连接测试成功");
            return true;
        } catch (Exception e) {
            log.error("TAOS数据库连接测试失败: {}", e.getMessage(), e);
            return false;
        }
    }
}