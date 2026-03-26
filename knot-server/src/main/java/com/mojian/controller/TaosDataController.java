package com.mojian.controller;

import com.mojian.service.taos.TaosDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * TAOS数据库测试控制层
 * 提供TAOS数据库功能测试接口
 */
@Slf4j
@RestController
@RequestMapping("/api/taos-test")
@RequiredArgsConstructor
@Api(tags = "TAOS数据库测试接口")
public class TaosDataController {

    private final TaosDataService taosDataService;

    /**
     * 测试TAOS数据库连接
     */
    @GetMapping("/test-connection")
    @ApiOperation("测试TAOS数据库连接")
    public Map<String, Object> testConnection() {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean isConnected = taosDataService.testConnection();
            result.put("success", isConnected);
            result.put("message", isConnected ? "TAOS数据库连接成功" : "TAOS数据库连接失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "TAOS数据库连接失败: " + e.getMessage());
            log.error("TAOS连接测试失败", e);
        }
        return result;
    }

    /**
     * 测试插入遥测数据
     */
    @PostMapping("/test-yc-insert")
    @ApiOperation("测试插入遥测数据")
    public Map<String, Object> testYCInsert(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long pointId = Long.valueOf(request.get("pointId").toString());
            Long stationId = Long.valueOf(request.get("stationId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String pointName = request.get("pointName").toString();
            String unit = request.get("unit").toString();

            // 模拟30条数据
            List<TaosDataService.YCData> dataList = new ArrayList<>();
            long currentTime = System.currentTimeMillis();

            for (int i = 0; i < 30; i++) {
                TaosDataService.YCData data = new TaosDataService.YCData();
                data.setTimestamp(currentTime - (i * 60000)); // 每分钟一条数据
                data.setValue(Math.random() * 100); // 随机值0-100
                data.setQuality((byte) 1); // 质量位正常
                data.setReserved(0.0);
                dataList.add(data);
            }

            taosDataService.insertYCData(pointId, stationId, deviceId, pointName, unit, dataList);

            result.put("success", true);
            result.put("message", "成功插入30条遥测数据");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "插入失败: " + e.getMessage());
            log.error("遥测数据插入测试失败", e);
        }
        return result;
    }

    /**
     * 测试插入遥信数据
     */
    @PostMapping("/test-yx-insert")
    @ApiOperation("测试插入遥信数据")
    public Map<String, Object> testYXInsert(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long pointId = Long.valueOf(request.get("pointId").toString());
            Long stationId = Long.valueOf(request.get("stationId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String pointName = request.get("pointName").toString();

            // 模拟30条数据
            List<TaosDataService.YXData> dataList = new ArrayList<>();
            long currentTime = System.currentTimeMillis();
            int[] states = {0, 1, -1};

            for (int i = 0; i < 30; i++) {
                TaosDataService.YXData data = new TaosDataService.YXData();
                data.setTimestamp(currentTime - (i * 60000)); // 每分钟一条数据
                data.setValue((short) states[i % 3]); // 状态变化
                data.setQuality((byte) 1); // 质量位正常
                data.setReserved(0.0);
                dataList.add(data);
            }

            taosDataService.insertYXData(pointId, stationId, deviceId, pointName, dataList);

            result.put("success", true);
            result.put("message", "成功插入30条遥信数据");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "插入失败: " + e.getMessage());
            log.error("遥信数据插入测试失败", e);
        }
        return result;
    }

    /**
     * 测试查询遥测数据（最近15分钟）
     */
    @GetMapping("/test-yc-query/{pointId}/{deviceId}")
    @ApiOperation("测试查询遥测数据")
    public Map<String, Object> testYCQuery(
            @ApiParam("测点ID") @PathVariable Long pointId,
            @ApiParam("设备ID") @PathVariable Long deviceId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TaosDataService.YCData> dataList = taosDataService.getRecentYCData(pointId, deviceId, 15);

            result.put("success", true);
            result.put("dataCount", dataList.size());
            result.put("data", dataList);
            result.put("message", "查询成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            log.error("遥测数据查询测试失败", e);
        }
        return result;
    }

    /**
     * 获取测试样本数据格式
     */
    @GetMapping("/sample-data")
    @ApiOperation("获取测试样本数据格式")
    public Map<String, Object> getSampleData() {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> ycSample = new HashMap<>();
        ycSample.put("pointId", "1001");
        ycSample.put("stationId", "1");
        ycSample.put("deviceId", "201");
        ycSample.put("pointName", "电压Uab");
        ycSample.put("unit", "V");

        Map<String, Object> yxSample = new HashMap<>();
        yxSample.put("pointId", "2001");
        yxSample.put("stationId", "1");
        yxSample.put("deviceId", "201");
        yxSample.put("pointName", "开关状态");

        result.put("ycSample", ycSample);
        result.put("yxSample", yxSample);
        result.put("message", "测试数据样本格式");

        return result;
    }
}