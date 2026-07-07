package com.meipao.edu.crm.repository;

import com.meipao.edu.crm.model.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    @Query("SELECT s FROM Student s WHERE s.deleted=false AND (s.name LIKE %:keyword% OR s.phone LIKE %:keyword%)")
    List<Student> searchByNameOrPhone(String keyword);
}
