package com.inventorymanagement.shared.events;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VendorCreatedEvent implements Serializable {
    private Long vendorId;
    private String name;
    private String email;
    private LocalDateTime createdAt;
}
