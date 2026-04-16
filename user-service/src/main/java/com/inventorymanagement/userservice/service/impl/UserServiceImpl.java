package com.inventorymanagement.userservice.service.impl;

import com.inventorymanagement.shared.enums.Role;
import com.inventorymanagement.shared.exception.ResourceNotFoundException;
import com.inventorymanagement.shared.response.PagedResponse;
import com.inventorymanagement.userservice.dto.request.UpdateUserRequest;
import com.inventorymanagement.userservice.dto.response.UserResponse;
import com.inventorymanagement.userservice.entity.User;
import com.inventorymanagement.userservice.mapper.UserMapper;
import com.inventorymanagement.userservice.repository.UserRepository;
import com.inventorymanagement.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable)
                .map(userMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUserOrThrow(id);

        if (StringUtils.hasText(request.getFullName())) {
            user.setFullName(request.getFullName());
        }
        if (StringUtils.hasText(request.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        }

        user = userRepository.save(user);
        log.info("User updated: {}", user.getUsername());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
        log.info("User deleted: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void updateRoles(Long id, Set<Role> roles) {
        User user = findUserOrThrow(id);
        user.setRoles(roles);
        userRepository.save(user);
        log.info("Roles updated for user: {} -> {}", user.getUsername(), roles);
    }

    @Override
    @Transactional
    public void enableUser(Long id) {
        User user = findUserOrThrow(id);
        user.setEnabled(true);
        userRepository.save(user);
        log.info("User enabled: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void disableUser(Long id) {
        User user = findUserOrThrow(id);
        user.setEnabled(false);
        userRepository.save(user);
        log.info("User disabled: {}", user.getUsername());
    }

    // ─────────────────────────────────────────────────────────
    // Helper
    // ─────────────────────────────────────────────────────────

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
