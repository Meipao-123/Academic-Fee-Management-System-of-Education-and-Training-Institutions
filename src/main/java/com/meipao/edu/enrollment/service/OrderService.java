package com.meipao.edu.enrollment.service;

import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import com.meipao.edu.enrollment.model.entity.Payment;

import java.util.List;

/** 报名订单服务 — 创建订单/支付/取消 (MDS MOD-002) */
public interface OrderService {
    EnrollmentOrder createOrder(Long campusId, Long studentId, Long classId, String couponCode);
    EnrollmentOrder getOrder(String orderNo);
    List<EnrollmentOrder> listAll();
    Payment initiatePayment(String orderNo, Payment.PaymentChannel channel);
    void cancelOrder(String orderNo);
}
