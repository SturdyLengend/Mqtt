package com.mojian.service.impl;


import com.mojian.mapper.ChartMapper;
import com.mojian.service.IChartService;
import com.mojian.vo.ChartData;
import com.mojian.vo.ChildData;
import com.mojian.vo.GroupData;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChartServiceImpl implements IChartService {
    private  final ChartMapper chartMapper;

    public   ChartServiceImpl (ChartMapper chartMapper){
        this.chartMapper = chartMapper;
    }

    public List<ChartData> getChartMapper(ChartData chartData){ return chartMapper.getChartMapper(chartData); };
    public List<GroupData> getTreeData(List<ChartData> chartDatas) {
        // 1. 查询原始数据



        // 2. 使用Stream API构建树形结构
        Map<String, GroupData> groupMap = new LinkedHashMap<>();

        chartDatas.stream().forEach(item -> {
            // 提取类型并解析数字（类似Node.js的numMatch逻辑）
            String type = item.getF1002_CODE();
            String numStr = type.replaceAll(".*?(\\d+)$", "$1"); // 正则提取末尾数字
            int num = numStr.isEmpty() ? 0 : Integer.parseInt(numStr);
            String groupLabel = "PCS" + num;

            // 创建或获取分组
            GroupData group = groupMap.computeIfAbsent(type, k ->
                    new GroupData(k, groupLabel,new ArrayList<>())
            );

            // 处理子项描述（分割desc字段）
            String[] descParts = item.getF1006_DESC().split("\\.");
            String childLabel = (descParts.length > 1)
                    ? String.join(".", Arrays.copyOfRange(descParts, 1, descParts.length))
                    : item.getF1006_DESC();

            // 创建子项并加入分组
            ChildData child = new ChildData(
                    item.getF1006_CODE(),
                    childLabel,
                    item.getF1006_YCNO()
            );
            group.getChildren().add(child);
        });

        // 3. 返回分组列表
        return new ArrayList<>(groupMap.values());
    }

}
