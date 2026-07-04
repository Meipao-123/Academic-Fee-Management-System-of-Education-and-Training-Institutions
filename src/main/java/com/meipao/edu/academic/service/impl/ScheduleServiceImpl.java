package com.meipao.edu.academic.service.impl;

import com.meipao.edu.academic.model.entity.Schedule;
import com.meipao.edu.academic.repository.ScheduleRepository;
import com.meipao.edu.academic.service.ScheduleService;
import com.meipao.edu.core.annotation.Auditable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleRepository scheduleRepository;

    @Override
    public List<Schedule> listSchedules(Long classId) {
        if (classId != null) return scheduleRepository.findByClassIdAndDeletedFalse(classId);
        return scheduleRepository.findAll();
    }

    @Override
    @Auditable(action = "CREATE_SCHEDULE", module = "ACA")
    @Transactional
    public Schedule createSchedule(Long campusId, Long classId, Long teacherId, Long roomId,
                                   Integer weekday, LocalTime timeStart, LocalTime timeEnd,
                                   LocalDate semesterStart, LocalDate semesterEnd) {
        Schedule schedule = Schedule.builder()
                .classId(classId).teacherId(teacherId).roomId(roomId)
                .weekday(weekday).timeStart(timeStart).timeEnd(timeEnd)
                .semesterStart(semesterStart).semesterEnd(semesterEnd)
                .build();
        schedule.setCampusId(campusId);
        schedule = scheduleRepository.save(schedule);
        log.info("排课创建: scheduleId={}, classId={}, teacherId={}", schedule.getId(), classId, teacherId);
        return schedule;
    }
}
