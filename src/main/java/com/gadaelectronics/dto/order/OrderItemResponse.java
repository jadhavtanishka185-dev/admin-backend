package com.gadaelectronics.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String name,
        String brand,
        BigDecimal price,
        Integer quantity,
        BigDecimal lineTotal
) {}

