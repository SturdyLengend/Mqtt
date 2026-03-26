-- TDengine 数据库初始化脚本
-- 执行顺序：在 TDengine 客户端中执行此脚本

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS iems;

-- 2. 使用数据库
USE iems;

-- 3. 创建超级表（设备数据）
CREATE STABLE IF NOT EXISTS st_device_data (
  ts TIMESTAMP,
  point_id INT,
  point_name BINARY(64),
  data_value DOUBLE,
  quality TINYINT
) TAGS (
  device_id BIGINT,
  device_name BINARY(64)
);

-- 4. 验证超级表创建成功
-- SHOW STABLES;

-- 5. （可选）手动创建示例设备表
-- CREATE TABLE IF NOT EXISTS t_device_001 USING st_device_data TAGS (1, '设备 001');

-- 完成！
-- 后续设备表会在数据插入时自动创建
