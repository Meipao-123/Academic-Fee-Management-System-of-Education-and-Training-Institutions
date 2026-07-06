package com.meipao.edu.crm.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/** 课时预警续费提醒 — CR-EDU-004 新增 */
@Entity @Table(name = "t_stu_renewal_alert")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RenewalAlert extends BaseEntity {
    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long courseId;
    @Column(nullable = false, precision = 6, scale = 1) private java.math.BigDecimal remainingHours;
    @Column(nullable = false, length = 10) private String alertLevel; // WARNING / URGENT
    private Boolean notifiedConsultant = false;
    private Boolean notifiedParent = false;
}
