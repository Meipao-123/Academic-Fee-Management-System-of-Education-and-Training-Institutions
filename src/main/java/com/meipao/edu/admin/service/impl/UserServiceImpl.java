package com.meipao.edu.admin.service.impl;

import com.meipao.edu.admin.model.entity.User;
import com.meipao.edu.admin.repository.UserRepository;
import com.meipao.edu.admin.service.UserService;
import com.meipao.edu.core.annotation.Auditable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Auditable(action = "CREATE_USER", module = "ADM")
    @Transactional
    public User createUser(Long campusId, String username, String rawPassword, String role) {
        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(role)
                .status("ACTIVE")
                .build();
        user.setCampusId(campusId);
        user = userRepository.save(user);
        log.info("用户创建: userId={}, username={}, role={}", user.getId(), username, role);
        return user;
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsernameAndDeletedFalse(username).orElse(null);
    }

    @Override
    public List<User> listAll() {
        return userRepository.findAll();
    }
}
