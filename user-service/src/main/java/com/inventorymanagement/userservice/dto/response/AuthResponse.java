package com.inventorymanagement.userservice.dto.response;

import com.inventorymanagement.shared.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";

    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Set<Role> roles;
}
