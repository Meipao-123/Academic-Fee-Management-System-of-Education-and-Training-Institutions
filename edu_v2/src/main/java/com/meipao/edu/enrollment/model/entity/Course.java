package com.meipao.edu.enrollment.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "t_enr_course")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Course extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private CourseType type;

    @Column(precision = 10, scale = 2)
    private BigDecimal unitPrice;

    private Integer totalHours;

    public enum CourseType { FIXED_HOURS, TERM, STAGE }
}
