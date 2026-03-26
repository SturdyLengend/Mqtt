package com.mojian.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * TAOS数据库数据源配置
 * 提供TAOS数据库专用JdbcTemplate和连接工具
 */
@Slf4j
@Configuration
public class TaosDataSourceConfig {

    @Autowired
    private DataSource dataSource;

    /**
     * 获取TAOS数据源专属JdbcTemplate
     * @return TAOS专用的JdbcTemplate
     * @throws SQLException SQL异常
     */
    @Bean("taosJdbcTemplate")
    public JdbcTemplate taosJdbcTemplate() throws SQLException {
        // 获取动态数据源中的TAOS数据源
        DynamicRoutingDataSource dynamicDataSource = (DynamicRoutingDataSource) dataSource;
        DataSource taosDataSource = dynamicDataSource.getDataSource("taos");

        if (taosDataSource == null) {
            throw new RuntimeException("TAOS数据源未配置或配置错误");
        }

        // 验证连接
        try (Connection conn = taosDataSource.getConnection()) {
            log.info("TAOS数据源连接成功：{}", conn.getMetaData().getDatabaseProductName());
        }

        JdbcTemplate jdbcTemplate = new JdbcTemplate(taosDataSource);
        jdbcTemplate.setQueryTimeout(30); // 设置查询超时时间为30秒
        return jdbcTemplate;
    }
}