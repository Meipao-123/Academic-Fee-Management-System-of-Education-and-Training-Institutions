package com.meipao.edu.enrollment.repository;

import com.meipao.edu.enrollment.model.entity.EnrollmentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<EnrollmentOrder, Long> {
    Optional<EnrollmentOrder> findByOrderNoAndDeletedFalse(String orderNo);
    List<EnrollmentOrder> findByStudentIdAndClassIdAndDeletedFalse(Long studentId, Long classId);
    @Query("SELECT DISTINCT o.studentId FROM EnrollmentOrder o WHERE o.classId = :classId AND o.status IN ('PENDING','PAID') AND o.deleted = false")
    List<Long> findEnrolledStudentIdsByClassId(Long classId);
    @Query("SELECT o FROM EnrollmentOrder o WHERE o.classId = :classId AND o.studentId = :studentId AND o.status IN ('PENDING','PAID') AND o.deleted = false")
    List<EnrollmentOrder> findActiveByClassIdAndStudentId(Long classId, Long studentId);
}
