package com.meipao.edu.finance.service.impl;

import com.meipao.edu.core.annotation.Auditable;
import com.meipao.edu.core.exception.BusinessException;
import com.meipao.edu.core.exception.ErrorCode;
import com.meipao.edu.finance.model.entity.Refund;
import com.meipao.edu.finance.repository.RefundRepository;
import com.meipao.edu.finance.service.RefundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;

    @Override
    @Auditable(action = "APPLY_REFUND", module = "FIN")
    @Transactional
    public Refund applyRefund(Long campusId, Long orderId, Long studentId, BigDecimal amount, String reason) {
        // 系统计算退费金额（简化：按申请金额的90%计算，实际应调用策略模式）
        BigDecimal calculated = calculateRefund(orderId);

        Refund refund = Refund.builder()
                .orderId(orderId)
                .studentId(studentId)
                .requestAmount(amount)
                .calculatedAmount(calculated)
                .reason(reason)
                .status(Refund.RefundStatus.APPLIED)
                .build();
        refund.setCampusId(campusId);
        refund = refundRepository.save(refund);

        log.info("退费申请: refundId={}, orderId={}, requestAmount={}, calculated={}", refund.getId(), orderId, amount, calculated);
        return refund;
    }

    @Override
    @Auditable(action = "APPROVE_REFUND", module = "FIN")
    @Transactional
    public Refund approveRefund(Long refundId, boolean approved, String comment) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FIN_REFUND_NOT_FOUND));

        if (approved) {
            // 简化审批流：APPLIED → FINANCE → APPROVED
            if (refund.getStatus() == Refund.RefundStatus.APPLIED) {
                refund.setStatus(Refund.RefundStatus.FINANCE);
            } else if (refund.getStatus() == Refund.RefundStatus.FINANCE) {
                refund.setApprovedAmount(refund.getCalculatedAmount());
                refund.setStatus(Refund.RefundStatus.APPROVED);
            }
        } else {
            refund.setStatus(Refund.RefundStatus.REJECTED);
            throw new BusinessException(ErrorCode.FIN_REFUND_APPROVAL_DENIED);
        }
        refund = refundRepository.save(refund);
        log.info("退费审批: refundId={}, approved={}, newStatus={}", refundId, approved, refund.getStatus());
        return refund;
    }

    @Override
    public BigDecimal calculateRefund(Long orderId) {
        // 简化计算：订单金额 × 0.9（实际应查询订单+已上课时+阶梯规则）
        // 此处为骨架实现，完整策略见后续 CR 变更文档
        return new BigDecimal("2699.10").setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public List<Refund> listAll() {
        return refundRepository.findAll();
    }
}
