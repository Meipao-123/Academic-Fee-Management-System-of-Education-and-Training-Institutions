package com.meipao.edu.academic.service.impl;

import com.meipao.edu.academic.model.entity.Schedule;
import com.meipao.edu.academic.repository.ScheduleRepository;
import com.meipao.edu.academic.service.ScheduleService;
import com.meipao.edu.core.annotation.Auditable;
import com.meipao.edu.core.exception.BusinessException;
import com.meipao.edu.core.exception.ErrorCode;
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

    /** 检查两个时间段是否重叠 */
    private boolean isOverlap(LocalTime s1, LocalTime e1, LocalTime s2, LocalTime e2) {
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    @Override
    @Auditable(action = "CREATE_SCHEDULE", module = "ACA")
    @Transactional
    public Schedule createSchedule(Long campusId, Long classId, Long teacherId, Long roomId,
                                   Integer weekday, LocalTime timeStart, LocalTime timeEnd,
                                   LocalDate semesterStart, LocalDate semesterEnd) {
        // 教师冲突检测
        List<Schedule> teacherSchedules = scheduleRepository
                .findByTeacherIdAndWeekdayAndDeletedFalse(teacherId, weekday);
        for (Schedule s : teacherSchedules) {
            if (isOverlap(timeStart, timeEnd, s.getTimeStart(), s.getTimeEnd())) {
                log.warn("教师排课冲突: teacherId={}, weekday={}, {}:00-{}:00 与现有 {}:00-{}:00 冲突",
                        teacherId, weekday, timeStart, timeEnd, s.getTimeStart(), s.getTimeEnd());
                throw new BusinessException(ErrorCode.ACA_SCHEDULE_CONFLICT);
            }
        }
        // 教室冲突检测
        if (roomId != null) {
            List<Schedule> roomSchedules = scheduleRepository
                    .findByRoomIdAndWeekdayAndDeletedFalse(roomId, weekday);
            for (Schedule s : roomSchedules) {
                if (isOverlap(timeStart, timeEnd, s.getTimeStart(), s.getTimeEnd())) {
                    log.warn("教室排课冲突: roomId={}, weekday={}, {}:00-{}:00 与现有 {}:00-{}:00 冲突",
                            roomId, weekday, timeStart, timeEnd, s.getTimeStart(), s.getTimeEnd());
                    throw new BusinessException(ErrorCode.ACA_SCHEDULE_CONFLICT);
                }
            }
        }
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
