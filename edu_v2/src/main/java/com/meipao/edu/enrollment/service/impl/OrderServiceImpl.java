package com.meipao.edu.enrollment.service.impl;

import com.meipao.edu.core.annotation.Auditable;
import com.meipao.edu.core.cache.CacheService;
import com.meipao.edu.core.exception.BusinessException;
import com.meipao.edu.core.exception.ErrorCode;
import com.meipao.edu.crm.model.entity.HoursAccount;
import com.meipao.edu.enrollment.model.entity.Course;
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
    private final com.meipao.edu.enrollment.repository.ClassRepository classRepository;
    private final com.meipao.edu.enrollment.repository.CourseRepository courseRepository;
    private final com.meipao.edu.crm.repository.HoursAccountRepository hoursAccountRepository;

    @Override
    @Transactional
    public EnrollmentOrder createOrder(Long campusId, Long studentId, Long classId, String couponCode) {
        // 校验：学员是否已报名该班级（未取消的订单）
        List<EnrollmentOrder> existing = orderRepository.findByStudentIdAndClassIdAndDeletedFalse(studentId, classId);
        boolean hasActive = existing.stream().anyMatch(o -> o.getStatus() != EnrollmentOrder.OrderStatus.CANCELLED);
        if (hasActive) {
            throw new BusinessException(ErrorCode.ENR_DUPLICATE_ENROLL);
        }
        // 校验：班级是否已满
        var clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ENR_ORDER_NOT_FOUND));
        int currentOccupied = orderRepository.findEnrolledStudentIdsByClassId(classId).size();
        if (currentOccupied >= clazz.getMaxCapacity()) {
            throw new BusinessException(ErrorCode.ENR_CLASS_FULL);
        }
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

        // 自动创建课时账户
        Long courseId = clazz.getCourseId();
        if (hoursAccountRepository.findByStudentIdAndCourseIdAndDeletedFalse(studentId, courseId).isEmpty()) {
            Course course = courseRepository.findById(courseId).orElse(null);
            int hours = course != null && course.getTotalHours() != null ? course.getTotalHours() : 30;
            HoursAccount account = HoursAccount.builder()
                    .studentId(studentId).courseId(courseId)
                    .totalHours(BigDecimal.valueOf(hours))
                    .consumedHours(BigDecimal.ZERO)
                    .giftHours(BigDecimal.ZERO)
                    .status("ACTIVE").build();
            account.setCampusId(campusId);
            hoursAccountRepository.save(account);
            log.info("课时账户已创建: studentId={}, courseId={}, hours={}", studentId, courseId, hours);
        }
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

        // 模拟支付成功：更新支付状态、订单状态和已付金额
        payment.setStatus(Payment.PaymentStatus.CONFIRMED);
        paymentRepository.save(payment);
        order.setStatus(EnrollmentOrder.OrderStatus.PAID);
        order.setPaidAmount(order.getTotalAmount().subtract(order.getDiscountAmount()));
        orderRepository.save(order);

        // 缓存支付令牌（防重复支付，10分钟有效）
        cacheService.set("payment:idempotent:" + orderNo, "1", Duration.ofMinutes(10));

        log.info("支付成功: orderNo={}, channel={}, transactionNo={}, amount={}",
                orderNo, channel, transactionNo, payment.getAmount());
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
