package com.meipao.edu.crm.repository;

import com.meipao.edu.crm.model.entity.RenewalAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RenewalAlertRepository extends JpaRepository<RenewalAlert, Long> {
    List<RenewalAlert> findByCampusIdAndAlertLevelOrderByCreatedAtDesc(Long campusId, String alertLevel);
    List<RenewalAlert> findByDeletedFalseOrderByCreatedAtDesc();
}
