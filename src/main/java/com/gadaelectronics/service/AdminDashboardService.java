package com.gadaelectronics.service;

import com.gadaelectronics.dto.admin.DashboardResponse;
import com.gadaelectronics.dto.order.OrderResponse;
import com.gadaelectronics.repository.OrderRepository;
import com.gadaelectronics.repository.ProductRepository;
import com.gadaelectronics.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.sumTotalRevenue();

        List<OrderResponse> recentOrders =
                orderRepository.findTop10ByOrderByCreatedAtDesc().stream().map(orderService::toResponse).toList();

        return new DashboardResponse(totalUsers, totalProducts, totalOrders, totalRevenue, recentOrders);
    }
}

