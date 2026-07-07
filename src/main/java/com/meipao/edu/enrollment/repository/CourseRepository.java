package com.meipao.edu.enrollment.repository;

import com.meipao.edu.enrollment.model.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByNameContainingAndDeletedFalse(String name);
    List<Course> findByDeletedFalse();
}
