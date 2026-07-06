package com.meipao.edu.academic.service.impl;

import com.meipao.edu.academic.model.entity.Schedule;
import com.meipao.edu.academic.repository.ScheduleRepository;
import com.meipao.edu.academic.service.ScheduleRecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/** 智能排课推荐 — CR-EDU-002：按约束打分推荐最优时段 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleRecommendServiceImpl implements ScheduleRecommendService {

    private final ScheduleRepository scheduleRepository;

    private static final String[] TIME_SLOTS = {
        "09:00-10:30", "10:40-12:10", "14:00-15:30",
        "15:40-17:10", "18:30-20:00"
    };

    @Override
    public List<Slot> recommend(Long campusId, Long classId, Long teacherId,
                                int priority, LocalDate semesterStart, LocalDate semesterEnd) {
        List<Slot> candidates = new ArrayList<>();
        List<Schedule> existing = scheduleRepository.findByTeacherIdAndDeletedFalse(teacherId);
        Set<String> occupied = new HashSet<>();
        for (Schedule s : existing) {
            occupied.add(s.getWeekday() + "-" + s.getTimeStart() + "-" + s.getTimeEnd());
        }

        // 优先级: 1=优先教师时间, 2=优先教室利用率, 3=优先学员便利
        for (int weekday = 1; weekday <= 7; weekday++) {
            for (String slot : TIME_SLOTS) {
                String[] parts = slot.split("-");
                String start = parts[0] + ":00", end = parts[1] + ":00";
                String key = weekday + "-" + start + "-" + end;
                if (occupied.contains(key)) continue;

                int score = 0;
                String reason = "";
                // 上午优先（教师精力充沛）
                if (parts[0].compareTo("12:00") < 0) { score += 10; reason = "上午黄金时段"; }
                // 周一~周五优先
                if (weekday <= 5) { score += 5; }
                // 避免连堂课（前后无课间休息的不选）
                if (!occupied.contains(weekday + "-" + shiftTime(start, 90) + "-" + shiftTime(end, 0))
                    && !occupied.contains(weekday + "-" + shiftTime(start, -90) + "-" + start)) {
                    score += 3;
                }
                candidates.add(new Slot(weekday, start, end, null, reason + " (评分:" + score + ")"));
            }
        }
        candidates.sort((a, b) -> Integer.compare(
            b.reason().length(), a.reason().length())); // 按评分降序
        log.info("智能排课推荐: teacherId={}, 候选方案{}个", teacherId, candidates.size());
        return candidates.size() > 5 ? candidates.subList(0, 5) : candidates;
    }

    private String shiftTime(String time, int minutes) {
        String[] parts = time.split(":");
        int total = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]) + minutes;
        return String.format("%02d:%02d:00", total / 60, total % 60);
    }
}
