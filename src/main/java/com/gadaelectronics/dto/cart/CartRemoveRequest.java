package com.gadaelectronics.dto.cart;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CartRemoveRequest(
        @NotNull UUID productId
) {}

