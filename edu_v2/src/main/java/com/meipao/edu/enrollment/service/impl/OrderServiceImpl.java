package com.meipao.edu.enrollment.service.impl;

import com.meipao.edu.core.annotation.Auditable;
import com.meipao.edu.core.cache.CacheService;
import com.meipao.edu.core.exception.BusinessException;
import com.meipao.edu.core.exception.ErrorCode;
import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import com.meipao.edu.enrollment.model.entity.Payment;
import com.meipao.edu.enrollment.repository.OrderRepository;
import com.meipao.edu.enrollment.repository.PaymentRepository;
import com.meipao.edu.enrollment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CacheService cacheService;

    @Override
    @Transactional
    public EnrollmentOrder createOrder(Long campusId, Long studentId, Long classId, String couponCode) {
        // 生成唯一订单号
        String orderNo = "ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        // 课程价格应在 CourseService 查询，这里使用固定值模拟
        BigDecimal totalAmount = new BigDecimal("2999.00");
        BigDecimal discountAmount = BigDecimal.ZERO;

        // 优惠码处理（简化：couponCode 非空则折扣 200）
        if (couponCode != null && !couponCode.isBlank()) {
            discountAmount = new BigDecimal("200.00");
        }

        EnrollmentOrder order = EnrollmentOrder.builder()
                .orderNo(orderNo)
                .studentId(studentId)
                .classId(classId)
                .totalAmount(totalAmount)
                .discountAmount(discountAmount)
                .paidAmount(BigDecimal.ZERO)
                .status(EnrollmentOrder.OrderStatus.PENDING)
                .promotionCode(couponCode)
                .build();
        order.setCampusId(campusId);
        order = orderRepository.save(order);

        log.info("订单创建: orderNo={}, studentId={}, amount={}", orderNo, studentId, totalAmount.subtract(discountAmount));
        return order;
    }

    @Override
    public EnrollmentOrder getOrder(String orderNo) {
        return orderRepository.findByOrderNoAndDeletedFalse(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ENR_ORDER_NOT_FOUND));
    }

    @Override
    public List<EnrollmentOrder> listAll() {
        return orderRepository.findAll();
    }

    @Override
    @Auditable(action = "INITIATE_PAYMENT", module = "ENR")
    @Transactional
    public Payment initiatePayment(String orderNo, Payment.PaymentChannel channel) {
        EnrollmentOrder order = getOrder(orderNo);
        if (order.getStatus() != EnrollmentOrder.OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.ENR_ORDER_CANNOT_CANCEL);
        }

        String transactionNo = "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        Payment payment = Payment.builder()
                .orderId(order.getId())
                .channel(channel)
                .transactionNo(transactionNo)
                .amount(order.getTotalAmount().subtract(order.getDiscountAmount()))
                .status(Payment.PaymentStatus.PENDING)
                .build();
        payment.setCampusId(order.getCampusId());
        payment = paymentRepository.save(payment);

        // 缓存支付令牌（防重复支付，10分钟有效）
        cacheService.set("payment:idempotent:" + orderNo, "1", Duration.ofMinutes(10));

        log.info("支付发起: orderNo={}, channel={}, transactionNo={}", orderNo, channel, transactionNo);
        return payment;
    }

    @Override
    @Auditable(action = "CANCEL_ORDER", module = "ENR")
    @Transactional
    public void cancelOrder(String orderNo) {
        EnrollmentOrder order = getOrder(orderNo);
        if (order.getStatus() != EnrollmentOrder.OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.ENR_ORDER_CANNOT_CANCEL);
        }
        order.setStatus(EnrollmentOrder.OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("订单取消: orderNo={}", orderNo);
    }
}
