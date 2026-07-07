package com.meipao.edu.crm.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.crm.model.entity.Student;
import com.meipao.edu.crm.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/crm/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;

    @GetMapping("/search")
    public ApiResponse<List<Student>> search(@RequestParam String keyword) {
        return ApiResponse.success(studentRepository.searchByNameOrPhone(keyword));
    }
}
