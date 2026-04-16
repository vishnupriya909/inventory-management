package com.inventorymanagement.userservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullName;

    @Size(max = 20)
    private String phoneNumber;

    @Email(message = "Email must be valid")
    private String email;
}
