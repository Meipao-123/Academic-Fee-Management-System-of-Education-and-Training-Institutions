package com.meipao.edu.enrollment.model.dto;

import com.meipao.edu.enrollment.model.entity.Clazz;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class ClassVO {
    private Long id;
    private Long courseId;
    private String courseName;
    private String name;
    private Long teacherId;
    private String teacherName;
    private String room;
    private Integer maxCapacity;
    private Integer occupiedCount;
    private LocalDate semesterStart;
    private LocalDate semesterEnd;

    public static ClassVO from(Clazz c, String courseName, String teacherName, int occupiedCount) {
        ClassVO vo = new ClassVO();
        vo.id = c.getId();
        vo.courseId = c.getCourseId();
        vo.courseName = courseName;
        vo.name = c.getName();
        vo.teacherId = c.getTeacherId();
        vo.teacherName = teacherName;
        vo.room = c.getRoom();
        vo.maxCapacity = c.getMaxCapacity();
        vo.occupiedCount = occupiedCount;
        vo.semesterStart = c.getSemesterStart();
        vo.semesterEnd = c.getSemesterEnd();
        return vo;
    }
}
