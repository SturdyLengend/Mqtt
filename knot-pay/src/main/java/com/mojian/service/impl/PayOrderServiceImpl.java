package com.mojian.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mojian.mapper.PayOrderMapper;
import com.mojian.service.IPayOrderService;
import com.mojian.vo.PayOrder;



/**
 * 订单Service业务层处理
 * 
 * @author ruoyi
 * @date 2024-06-11
 */
@Service
public class PayOrderServiceImpl implements IPayOrderService {
    @Autowired
    private PayOrderMapper payOrderMapper;

   

    /**
     * 查询订单
     * 
     * @param orderNumber 订单号
     * @return 订单集合
     */
    @Override
    public PayOrder selectPayOrderByOrderNumber(String orderNumber) {
        return payOrderMapper.selectPayOrderByOrderNumber(orderNumber);
    }

   
}
