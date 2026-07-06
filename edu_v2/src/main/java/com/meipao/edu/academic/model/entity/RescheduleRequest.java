package com.meipao.edu.academic.model.entity;

import com.meipao.edu.core.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity @Table(name = "t_aca_reschedule")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RescheduleRequest extends BaseEntity {
    @Column(nullable = false) private Long scheduleId;
    @Column(nullable = false) private LocalDate newDate;
    @Column(nullable = false) private LocalTime newTimeStart;
    @Column(nullable = false) private LocalTime newTimeEnd;
    @Column(length = 500) private String reason;
    @Enumerated(EnumType.STRING) private RescheduleStatus status = RescheduleStatus.PENDING;
    private LocalDateTime deadline;
    public enum RescheduleStatus { PENDING, AGREED, REJECTED, TIMEOUT, COORDINATING, CANCELLED }
}
