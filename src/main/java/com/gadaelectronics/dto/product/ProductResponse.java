package com.gadaelectronics.dto.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String brand,
        BigDecimal price,
        String category,
        String imageUrl,
        String description,
        Instant createdAt
) {}

