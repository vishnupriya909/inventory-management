package com.inventorymanagement.shared.events;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CustomerCreatedEvent implements Serializable {
    private Long customerId;
    private String name;
    private String email;
    private LocalDateTime createdAt;
}
