package com.meipao.edu.academic.repository;

import com.meipao.edu.academic.model.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByClassIdAndDeletedFalse(Long classId);
    List<Schedule> findByTeacherIdAndDeletedFalse(Long teacherId);
}
