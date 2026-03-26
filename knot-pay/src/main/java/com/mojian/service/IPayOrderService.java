package com.mojian.service;

import com.mojian.vo.PayOrder;

public interface IPayOrderService {

	
	/**
     * 查询订单
     * 
     * @param orderNumber 订单号
     * @return 订单集合
     */
    public PayOrder selectPayOrderByOrderNumber(String orderNumber) ;
		
	

}
