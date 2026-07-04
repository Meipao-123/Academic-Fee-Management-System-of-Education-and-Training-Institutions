package com.meipao.edu.enrollment.repository;

import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<EnrollmentOrder, Long> {
    Optional<EnrollmentOrder> findByOrderNoAndDeletedFalse(String orderNo);
}
