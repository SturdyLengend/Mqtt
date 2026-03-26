package com.mojian.PollingTask;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

//@Component
//public class DatabasePollingTask {
//
//    @Scheduled(fixedRate = 1000)
//    public void pollDatabase() {
//
//        try {
//            //直接运行定时器
//            System.out.println("定时器执行");
//        } catch (Exception e) {
//            // 异常处理（避免任务因异常终止）
//            System.err.println("数据库查询失败：" + e.getMessage());
//        }
//    }
//}
