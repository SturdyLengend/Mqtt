package com.mojian.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mojian.vo.PayOrder;

public interface PayService {
    String payUrl(PayOrder payOrder);

    String notify(HttpServletRequest servletRequest, HttpServletResponse response);

    PayOrder query(PayOrder payOrder);

    PayOrder refund(PayOrder payOrder);
}
