package com.inventorymanagement.shared.events;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PasswordResetEvent implements Serializable {
    private Long userId;
    private String email;
    private String resetToken;
    private LocalDateTime requestedAt;
}
