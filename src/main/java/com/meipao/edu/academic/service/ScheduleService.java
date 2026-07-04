package com.meipao.edu.academic.service;

import com.meipao.edu.academic.model.entity.Schedule;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** 排课服务 — 创建排课/查询 (MDS MOD-003) */
public interface ScheduleService {
    List<Schedule> listSchedules(Long classId);
    Schedule createSchedule(Long campusId, Long classId, Long teacherId, Long roomId,
                            Integer weekday, LocalTime timeStart, LocalTime timeEnd,
                            LocalDate semesterStart, LocalDate semesterEnd);
}
