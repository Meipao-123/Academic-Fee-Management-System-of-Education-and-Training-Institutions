package com.meipao.edu.academic.controller;

import com.meipao.edu.academic.model.dto.ScheduleVO;
import com.meipao.edu.academic.model.entity.Schedule;
import com.meipao.edu.academic.service.ScheduleRecommendService;
import com.meipao.edu.academic.service.ScheduleService;
import com.meipao.edu.admin.repository.UserRepository;
import com.meipao.edu.enrollment.repository.ClassRepository;
import com.meipao.edu.core.model.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/academic")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final ScheduleRecommendService recommendService;
    private final ClassRepository classRepository;
    private final UserRepository userRepository;

    @GetMapping("/schedules")
    public ApiResponse<List<ScheduleVO>> list(@RequestParam(required = false) Long classId) {
        List<Schedule> schedules = scheduleService.listSchedules(classId);
        List<ScheduleVO> vos = schedules.stream().map(s -> {
            String className = classRepository.findById(s.getClassId())
                    .map(c -> c.getName()).orElse("ID:" + s.getClassId());
            String teacherName = userRepository.findById(s.getTeacherId())
                    .map(u -> u.getUsername()).orElse("ID:" + s.getTeacherId());
            return ScheduleVO.from(s, className, teacherName);
        }).collect(Collectors.toList());
        return ApiResponse.success(vos);
    }

    @PostMapping("/schedules")
    public ApiResponse<Schedule> create(@Valid @RequestBody CreateScheduleRequest req) {
        return ApiResponse.success(scheduleService.createSchedule(
                req.campusId, req.classId, req.teacherId, req.roomId,
                req.weekday, req.timeStart, req.timeEnd, req.semesterStart, req.semesterEnd));
    }

    @PostMapping("/schedules/{scheduleId}/reschedule")
    public ApiResponse<String> reschedule(@PathVariable Long scheduleId) {
        return ApiResponse.success("reschedule_" + scheduleId);
    }

    @PostMapping("/schedules/recommend")
    public ApiResponse<List<ScheduleRecommendService.Slot>> recommend(
            @RequestParam Long campusId, @RequestParam Long classId,
            @RequestParam Long teacherId, @RequestParam(defaultValue = "1") int priority,
            @RequestParam String semesterStart, @RequestParam String semesterEnd) {
        return ApiResponse.success(recommendService.recommend(
                campusId, classId, teacherId, priority,
                LocalDate.parse(semesterStart), LocalDate.parse(semesterEnd)));
    }

    @PostMapping("/attendance")
    public ApiResponse<String> attendance() {
        return ApiResponse.success("attendance_recorded");
    }

    public record CreateScheduleRequest(@NotNull Long campusId, @NotNull Long classId, @NotNull Long teacherId,
                                        Long roomId, @NotNull Integer weekday, @NotNull LocalTime timeStart,
                                        @NotNull LocalTime timeEnd, @NotNull LocalDate semesterStart,
                                        @NotNull LocalDate semesterEnd) {}
}
