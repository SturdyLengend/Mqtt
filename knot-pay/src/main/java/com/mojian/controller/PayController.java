package com.mojian.controller;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mojian.utils.AspectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mojian.service.IPayOrderService;
import com.mojian.service.PayService;
import com.mojian.vo.PayOrder;


import cn.hutool.extra.tokenizer.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(name = "支付业务")
@RequestMapping("/pay/{channel}")
@RestController
public class PayController  { 

	 @Autowired(required = false)
	    private Map<String, PayService> payServiceMap; // alipay wechat sqb
	 
	 @PostConstruct
	    public void init() {
	        if (payServiceMap == null) {
	            payServiceMap = new HashMap<>();
	        } else {
	            payServiceMap.forEach((k, v) -> { 
	            });
	        }
	    }
	 @Autowired
	    private IPayOrderService payOrderService;

	    @Operation(summary = "支付")
	    @Parameters({
	            @Parameter(name = "channel", description = "支付方式", required = true),
	            @Parameter(name = "orderNumber", description = "订单号", required = true)
	    })
	    @GetMapping("/url/{orderNumber}")
	    public  Result url(@PathVariable String channel, @PathVariable String orderNumber) throws Exception {
	        PayService payService = payServiceMap.get("pay:service:" + channel );
	        PayOrder payOrder = payOrderService.selectPayOrderByOrderNumber(orderNumber);
	        return success(payService.payUrl(payOrder));
	    }
	    
/**
 * 
 * @param channel
 * @param request
 * @param response
 * @return
 * @throws Exception
 */
	    @Operation(summary = "支付查询订单")
	    @Parameters({
	            @Parameter(name = "channel", description = "支付方式", required = true)
	    })
	    @PostMapping("/notify")
	    public String notify(@PathVariable String channel, HttpServletRequest request, HttpServletResponse response)
	            throws Exception {
	        PayService payService = payServiceMap.get("pay:service:" + channel );
	        return payService.notify(request, response);
	    }
	    
	    @Operation(summary = "查询支付状态")
	    @Parameters({
	            @Parameter(name = "channel", description = "支付方式", required = true),
	            @Parameter(name = "orderNumber", description = "订单号", required = true)
	    })
	    @PostMapping("/query/{orderNumber}")
	    public Result query(@PathVariable String channel, @PathVariable(name = "orderNumber") String orderNumber)
	            throws Exception {
	        PayService payService = payServiceMap.get("pay:service:" + channel );
	        PayOrder payOrder = payOrderService.selectPayOrderByOrderNumber(orderNumber);
	        return success(payService.query(payOrder));
	    }
	    
	    /**
	     * 返回成功消息
	     */
	    public Result success(Object data)
	    {
	        return success(data);
	    }
	    /**
	     * 返回成功消息
	     */
		 public Result success(String string)
	    {
	        return success(string);
	    }


}
