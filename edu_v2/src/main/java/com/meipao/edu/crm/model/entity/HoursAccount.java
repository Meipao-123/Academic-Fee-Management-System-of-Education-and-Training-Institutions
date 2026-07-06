package com.meipao.edu.crm.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/** 学员课时账户 — CR-EDU-004 新增 */
@Entity @Table(name = "t_stu_hours_account")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HoursAccount extends BaseEntity {
    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long courseId;
    @Column(nullable = false, precision = 6, scale = 1) private java.math.BigDecimal totalHours;
    @Column(nullable = false, precision = 6, scale = 1) private java.math.BigDecimal consumedHours = java.math.BigDecimal.ZERO;
    @Column(nullable = false, precision = 6, scale = 1) private java.math.BigDecimal giftHours = java.math.BigDecimal.ZERO;
    @Column(length = 20) private String status = "ACTIVE";
}
