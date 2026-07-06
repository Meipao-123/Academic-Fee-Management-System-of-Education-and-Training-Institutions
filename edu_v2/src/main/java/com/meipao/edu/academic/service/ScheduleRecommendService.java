package com.meipao.edu.academic.service;

import com.meipao.edu.academic.model.entity.Schedule;
import java.time.LocalDate;
import java.util.List;

/** 智能排课推荐 — CR-EDU-002 */
public interface ScheduleRecommendService {
    /** 根据约束推荐最优排课方案 */
    List<ScheduleRecommendService.Slot> recommend(Long campusId, Long classId, Long teacherId,
                                                   int priority, LocalDate semesterStart, LocalDate semesterEnd);
    record Slot(int weekday, String timeStart, String timeEnd, Long roomId, String reason) {}
}
