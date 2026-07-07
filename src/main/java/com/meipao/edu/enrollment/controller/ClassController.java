package com.meipao.edu.enrollment.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.enrollment.model.entity.Clazz;
import com.meipao.edu.enrollment.repository.ClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollment/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassRepository classRepository;

    @GetMapping
    public ApiResponse<List<Clazz>> list(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank())
            return ApiResponse.success(classRepository.findByNameContainingAndDeletedFalse(keyword));
        return ApiResponse.success(classRepository.findByDeletedFalse());
    }

    @PostMapping
    public ApiResponse<Clazz> create(@RequestBody Clazz clazz) {
        return ApiResponse.success(classRepository.save(clazz));
    }

    @PutMapping("/{id}")
    public ApiResponse<Clazz> update(@PathVariable Long id, @RequestBody Clazz clazz) {
        Clazz existing = classRepository.findById(id).orElseThrow();
        existing.setName(clazz.getName());
        existing.setTeacherId(clazz.getTeacherId());
        existing.setRoom(clazz.getRoom());
        existing.setMaxCapacity(clazz.getMaxCapacity());
        existing.setSemesterStart(clazz.getSemesterStart());
        existing.setSemesterEnd(clazz.getSemesterEnd());
        return ApiResponse.success(classRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        Clazz clazz = classRepository.findById(id).orElseThrow();
        clazz.setDeleted(true);
        classRepository.save(clazz);
        return ApiResponse.success("deleted");
    }
}
