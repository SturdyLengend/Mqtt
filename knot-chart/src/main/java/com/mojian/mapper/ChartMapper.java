package com.mojian.mapper;



import com.mojian.vo.ChartData;

import java.util.List;
public interface ChartMapper {
        /**
         * 查询曲线信息
         *
         * @param chartData 曲线信息
         * @return 曲线信息集合
         */
        public List<ChartData> getChartMapper(ChartData chartData);
}
