package com.meipao.edu.admin.controller;

import com.meipao.edu.admin.model.entity.User;
import com.meipao.edu.admin.service.UserService;
import com.meipao.edu.core.model.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public ApiResponse<List<User>> listUsers() {
        return ApiResponse.success(userService.listAll());
    }

    @PostMapping("/users")
    public ApiResponse<User> createUser(@Valid @RequestBody CreateUserRequest req) {
        return ApiResponse.success(
                userService.createUser(req.campusId, req.username, req.password, req.role));
    }

    @PutMapping("/users/{id}")
    public ApiResponse<User> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        return ApiResponse.success(userService.updateUser(id, req.username, req.role, req.status));
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success("deleted");
    }

    @PutMapping("/configs")
    public ApiResponse<String> updateConfig() {
        return ApiResponse.success("config_updated"); // 配置暂骨架
    }

    @GetMapping("/audit-logs")
    public ApiResponse<String> auditLogs() {
        return ApiResponse.success("audit_logs"); // 审计日志暂骨架
    }

    public record CreateUserRequest(@NotNull Long campusId, @NotBlank String username,
                                    @NotBlank String password, @NotBlank String role) {}
    public record UpdateUserRequest(String username, String role, String status) {}
}
