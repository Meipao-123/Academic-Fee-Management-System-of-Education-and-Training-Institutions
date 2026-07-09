package com.meipao.edu.crm.repository;

import com.meipao.edu.crm.model.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    @Query("SELECT s FROM Student s WHERE s.deleted=false AND s.status<>'LOST' AND (s.name LIKE %:keyword% OR s.phone LIKE %:keyword%)")
    List<Student> searchByNameOrPhone(String keyword);
    Optional<Student> findByLeadIdAndDeletedFalse(Long leadId);
    List<Student> findByDeletedFalse();
    List<Student> findByIdInAndDeletedFalse(List<Long> ids);
}
