package com.meipao.edu.admin.service;

import com.meipao.edu.admin.model.entity.User;
import java.util.List;

/** 用户管理服务 (MDS MOD-006) */
public interface UserService {
    User createUser(Long campusId, String username, String rawPassword, String role);
    User findByUsername(String username);
    List<User> listAll();
    User updateUser(Long id, String username, String role, String status);
    void deleteUser(Long id);
}
