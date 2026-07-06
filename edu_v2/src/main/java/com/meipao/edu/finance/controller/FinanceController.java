package com.meipao.edu.finance.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.finance.model.entity.Refund;
import com.meipao.edu.finance.service.RefundService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final RefundService refundService;

    @GetMapping("/ledgers")
    public ApiResponse<String> listLedgers() {
        return ApiResponse.success("ledgers"); // 台账暂保持骨架
    }

    @GetMapping("/refunds")
    public ApiResponse<List<Refund>> listRefunds() {
        return ApiResponse.success(refundService.listAll());
    }

    @PostMapping("/refunds")
    public ApiResponse<Refund> createRefund(@Valid @RequestBody RefundRequest req) {
        return ApiResponse.success(
                refundService.applyRefund(req.campusId, req.orderId, req.studentId, req.amount, req.reason));
    }

    @PostMapping("/refunds/{refundId}/approve")
    public ApiResponse<Refund> approveRefund(@PathVariable Long refundId,
                                             @Valid @RequestBody ApproveRequest req) {
        return ApiResponse.success(refundService.approveRefund(refundId, req.approved, req.comment));
    }

    @GetMapping("/refunds/{orderId}/calculate")
    public ApiResponse<BigDecimal> calculate(@PathVariable Long orderId) {
        return ApiResponse.success(refundService.calculateRefund(orderId));
    }

    public record RefundRequest(@NotNull Long campusId, @NotNull Long orderId,
                                @NotNull Long studentId, @NotNull BigDecimal amount, String reason) {}
    public record ApproveRequest(@NotNull Boolean approved, String comment) {}
}
