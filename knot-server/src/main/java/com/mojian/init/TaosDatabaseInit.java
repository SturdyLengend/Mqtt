package com.mojian.init;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * TAOS 数据库初始化服务
 * 负责在应用启动时自动创建所需的 TAOS 表结构
 */
@Slf4j
@Component
public class TaosDatabaseInit {

    @Autowired
    @Qualifier("taosJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 数据库初始化方法
     * 在 Spring 容器加载完成后自动执行
     */
    @PostConstruct
    public void initDatabase() {
        try {
            log.info("开始初始化 TAOS 数据库表结构...");

            // 创建超级表
            createSuperTables();

            log.info("TAOS 数据库表结构初始化完成！");
        } catch (Exception e) {
            log.error("TAOS 数据库初始化失败：{}", e.getMessage(), e);
            // 不抛异常，允许启动（可能 TDengine 暂未连接）
        }
    }

    /**
     * 创建超级表（适用于设备数据采集）
     * 按设备分表，表内用 point_id 区分 1000 个测点
     */
    private void createSuperTables() {
        // 设备数据超级表 - TDengine 3.0 语法：列名用反引号包裹，TAGS 内字段也需要反引号
        String sql = "CREATE STABLE IF NOT EXISTS st_device_data (" +
            "`ts` TIMESTAMP, " +
            "`point_id` INT, " +
            "`point_name` BINARY(64), " +
            "`data_value` DOUBLE, " +
            "`quality` TINYINT" +
        ") TAGS (" +
            "`device_id` BIGINT, " +
            "`device_name` BINARY(64)" +
        ")";

        createTableIfNotExists(sql);
        log.info("创建超级表 st_device_data 完成");
    }

    /**
     * 安全执行 SQL 语句（不存在才创建）
     */
    private void createTableIfNotExists(String sql) {
        try {
            jdbcTemplate.execute(sql);
            log.debug("成功执行 SQL: {}", sql.replaceAll("\\s+", " ").trim());
        } catch (Exception e) {
            // TDengine 中表已存在时会报错，忽略此类错误
            if (e.getMessage() != null &&
                (e.getMessage().contains("already exists") || e.getMessage().contains("Table already exists"))) {
                log.debug("表已存在，跳过创建");
            } else {
                log.error("执行 SQL 失败：{}", sql, e);
                throw e;
            }
        }
    }
}
