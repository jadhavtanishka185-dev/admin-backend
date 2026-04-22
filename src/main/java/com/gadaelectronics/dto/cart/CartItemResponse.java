package com.gadaelectronics.dto.cart;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        String name,
        String brand,
        BigDecimal price,
        String imageUrl,
        Integer quantity,
        BigDecimal lineTotal
) {}

