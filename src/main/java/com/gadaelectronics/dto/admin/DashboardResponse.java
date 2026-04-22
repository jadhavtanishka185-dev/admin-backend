package com.gadaelectronics.dto.admin;

import com.gadaelectronics.dto.order.OrderResponse;
import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long totalUsers,
        long totalProducts,
        long totalOrders,
        BigDecimal totalRevenue,
        List<OrderResponse> recentOrders
) {}

