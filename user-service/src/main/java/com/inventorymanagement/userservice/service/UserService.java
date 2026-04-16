package com.inventorymanagement.userservice.service;

import com.inventorymanagement.shared.enums.Role;
import com.inventorymanagement.shared.response.PagedResponse;
import com.inventorymanagement.userservice.dto.request.UpdateUserRequest;
import com.inventorymanagement.userservice.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

import java.util.Set;

public interface UserService {

    UserResponse getUserById(Long id);

    UserResponse getUserByUsername(String username);

    PagedResponse<UserResponse> getAllUsers(Pageable pageable);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);

    void updateRoles(Long id, Set<Role> roles);

    void enableUser(Long id);

    void disableUser(Long id);
}
