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

    @GetMapping
    public ApiResponse<List<Student>> list() {
        return ApiResponse.success(studentRepository.findByDeletedFalse());
    }

    @GetMapping("/search")
    public ApiResponse<List<Student>> search(@RequestParam String keyword) {
        return ApiResponse.success(studentRepository.searchByNameOrPhone(keyword));
    }

    @PostMapping
    public ApiResponse<Student> create(@RequestBody Student student) {
        student.setId(null);
        student.setDeleted(false);
        student.setStatus(Student.StudentStatus.ACTIVE);
        return ApiResponse.success(studentRepository.save(student));
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> update(@PathVariable Long id, @RequestBody Student body) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学员不存在"));
        if (body.getName() != null) existing.setName(body.getName());
        if (body.getPhone() != null) existing.setPhone(body.getPhone());
        if (body.getWechatId() != null) existing.setWechatId(body.getWechatId());
        if (body.getAgeGroup() != null) existing.setAgeGroup(body.getAgeGroup());
        if (body.getStatus() != null) existing.setStatus(body.getStatus());
        return ApiResponse.success(studentRepository.save(existing));
    }
}
