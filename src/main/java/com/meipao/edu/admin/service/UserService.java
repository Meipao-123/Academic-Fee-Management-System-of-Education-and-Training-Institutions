package com.meipao.edu.admin.service;

import com.meipao.edu.admin.model.entity.User;

/** 用户管理服务 (MDS MOD-006) */
public interface UserService {
    User createUser(Long campusId, String username, String rawPassword, String role);
    User findByUsername(String username);
}
