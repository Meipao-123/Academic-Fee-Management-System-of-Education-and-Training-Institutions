package com.meipao.edu.academic.model.dto;

import com.meipao.edu.academic.model.entity.Schedule;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter
public class ScheduleVO {
    private Long id;
    private Long classId;
    private String className;
    private Long teacherId;
    private String teacherName;
    private Long roomId;
    private Integer weekday;
    private LocalTime timeStart;
    private LocalTime timeEnd;
    private LocalDate semesterStart;
    private LocalDate semesterEnd;

    public static ScheduleVO from(Schedule s, String className, String teacherName) {
        ScheduleVO vo = new ScheduleVO();
        vo.id = s.getId();
        vo.classId = s.getClassId();
        vo.className = className;
        vo.teacherId = s.getTeacherId();
        vo.teacherName = teacherName;
        vo.roomId = s.getRoomId();
        vo.weekday = s.getWeekday();
        vo.timeStart = s.getTimeStart();
        vo.timeEnd = s.getTimeEnd();
        vo.semesterStart = s.getSemesterStart();
        vo.semesterEnd = s.getSemesterEnd();
        return vo;
    }
}
