package com.meipao.edu.academic.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity @Table(name = "t_aca_schedule")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Schedule extends BaseEntity {
    @Column(nullable = false) private Long classId;
    @Column(nullable = false) private Long teacherId;
    private Long roomId;
    @Column(nullable = false) private Integer weekday;
    @Column(nullable = false) private LocalTime timeStart;
    @Column(nullable = false) private LocalTime timeEnd;
    @Column(nullable = false) private LocalDate semesterStart;
    @Column(nullable = false) private LocalDate semesterEnd;
}
