package com.meipao.edu.finance.repository;

import com.meipao.edu.finance.model.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {
    List<Refund> findByOrderIdAndDeletedFalse(Long orderId);
    List<Refund> findByStatusAndDeletedFalse(Refund.RefundStatus status);
}
