package com.meipao.edu.enrollment.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import com.meipao.edu.enrollment.model.entity.Payment;
import com.meipao.edu.enrollment.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollment/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ApiResponse<List<EnrollmentOrder>> list() {
        return ApiResponse.success(orderService.listAll());
    }

    @PostMapping
    public ApiResponse<EnrollmentOrder> create(@Valid @RequestBody CreateOrderRequest req) {
        return ApiResponse.success(
                orderService.createOrder(req.campusId, req.studentId, req.classId, req.couponCode));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<EnrollmentOrder> get(@PathVariable String orderId) {
        return ApiResponse.success(orderService.getOrder(orderId));
    }

    @PostMapping("/{orderId}/payment")
    public ApiResponse<Payment> pay(@PathVariable String orderId, @Valid @RequestBody PayRequest req) {
        return ApiResponse.success(
                orderService.initiatePayment(orderId, Payment.PaymentChannel.valueOf(req.channel)));
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<String> cancel(@PathVariable String orderId) {
        orderService.cancelOrder(orderId);
        return ApiResponse.success("cancelled");
    }

    public record CreateOrderRequest(@NotNull Long studentId, @NotNull Long classId,
                                     String couponCode, @NotNull Long campusId) {}
    public record PayRequest(@NotBlank String channel) {}
}
