package com.gadaelectronics.dto.order;

import com.gadaelectronics.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus status
) {}

