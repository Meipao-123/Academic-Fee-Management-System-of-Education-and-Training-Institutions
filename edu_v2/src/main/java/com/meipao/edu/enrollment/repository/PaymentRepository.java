package com.meipao.edu.enrollment.repository;

import com.meipao.edu.enrollment.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionNo(String transactionNo);
    Optional<Payment> findByOrderId(Long orderId);
}
