package com.inventorymanagement.userservice.service;

import com.inventorymanagement.userservice.dto.request.*;
import com.inventorymanagement.userservice.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String refreshToken);

    void changePassword(Long userId, ChangePasswordRequest request);
}
