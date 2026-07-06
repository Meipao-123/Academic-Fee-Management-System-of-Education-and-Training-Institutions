package com.meipao.edu.finance.service;

import com.meipao.edu.finance.model.entity.Refund;
import java.math.BigDecimal;
import java.util.List;

/** 退费服务 — 退费申请/审批/执行 (MDS MOD-004) */
public interface RefundService {
    Refund applyRefund(Long campusId, Long orderId, Long studentId, BigDecimal amount, String reason);
    Refund approveRefund(Long refundId, boolean approved, String comment);
    BigDecimal calculateRefund(Long orderId);
    List<Refund> listAll();
}
