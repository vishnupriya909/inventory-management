package com.inventorymanagement.shared.events;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RestockedEvent implements Serializable {
    private Long productId;
    private String productName;
    private String sku;
    private int quantityAdded;
    private int newTotalQuantity;
    private LocalDateTime restockedAt;
}
