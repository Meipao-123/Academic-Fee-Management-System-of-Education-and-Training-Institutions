package com.meipao.edu.enrollment.repository;

import com.meipao.edu.enrollment.model.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<Clazz, Long> {
    List<Clazz> findByNameContainingAndDeletedFalse(String name);
    List<Clazz> findByDeletedFalse();
}
