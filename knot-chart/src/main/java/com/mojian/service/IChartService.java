package com.mojian.service;



import com.mojian.vo.ChartData;
import com.mojian.vo.GroupData;

import java.util.List;

public interface IChartService {
    public List<ChartData> getChartMapper(ChartData chartData);
    public List<GroupData> getTreeData(List<ChartData> chartDatas);
}
