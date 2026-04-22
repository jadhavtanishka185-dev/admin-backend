package com.gadaelectronics.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductUpsertRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 120) String brand,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
        @NotBlank @Size(max = 120) String category,
        @Size(max = 500) String imageUrl,
        @Size(max = 5000) String description
) {}

