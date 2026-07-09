package com.meipao.edu.crm.repository;

import com.meipao.edu.crm.model.entity.HoursAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoursAccountRepository extends JpaRepository<HoursAccount, Long> {
    Optional<HoursAccount> findByStudentIdAndCourseIdAndDeletedFalse(Long studentId, Long courseId);

    /** 查询剩余课时 ≤5 的学员（即将耗课） */
    @Query("SELECT h FROM HoursAccount h WHERE h.deleted = false AND (h.totalHours - h.consumedHours) <= 5 AND h.status = 'ACTIVE' ORDER BY (h.totalHours - h.consumedHours) ASC")
    List<HoursAccount> findLowHoursStudents();
    List<HoursAccount> findByDeletedFalseOrderByIdAsc();
}
