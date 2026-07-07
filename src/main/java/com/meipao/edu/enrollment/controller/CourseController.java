package com.meipao.edu.enrollment.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.enrollment.model.entity.Course;
import com.meipao.edu.enrollment.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollment/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;

    @GetMapping
    public ApiResponse<List<Course>> list(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank())
            return ApiResponse.success(courseRepository.findByNameContainingAndDeletedFalse(keyword));
        return ApiResponse.success(courseRepository.findByDeletedFalse());
    }

    @PostMapping
    public ApiResponse<Course> create(@RequestBody Course course) {
        return ApiResponse.success(courseRepository.save(course));
    }
}
