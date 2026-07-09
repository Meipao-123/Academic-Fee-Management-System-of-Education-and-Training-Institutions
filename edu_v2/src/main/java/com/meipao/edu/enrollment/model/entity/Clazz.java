package com.meipao.edu.enrollment.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "t_enr_class")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Clazz extends BaseEntity {

    @Column(nullable = false)
    private Long courseId;

    @Column(nullable = false, length = 100)
    private String name;

    private Long teacherId;

    @Column(length = 50)
    private String room;

    @Column(nullable = false)
    private Integer maxCapacity;

    @Builder.Default
    private Integer occupiedCount = 0;

    private LocalDate semesterStart;
    private LocalDate semesterEnd;
}
