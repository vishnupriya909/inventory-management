package com.inventorymanagement.shared.events;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LowStockEvent implements Serializable {
    private Long productId;
    private String productName;
    private String sku;
    private int currentQuantity;
    private int reorderLevel;
    private LocalDateTime detectedAt;
}
