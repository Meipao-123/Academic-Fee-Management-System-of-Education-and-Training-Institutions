package com.meipao.edu.academic.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "t_aca_attendance")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Attendance extends BaseEntity {
    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long lessonId;
    @Column(nullable = false, length = 20) @Enumerated(EnumType.STRING) private AttendanceStatus status;
    @Column(length = 20) private String method;
    @Column(length = 20) private String hourType = "NORMAL";
    private LocalDateTime checkInTime;
    public enum AttendanceStatus { PRESENT, LATE, ABSENT, LEAVE }
}
