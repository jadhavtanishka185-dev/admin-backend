package com.gadaelectronics.service;

import com.gadaelectronics.dto.order.OrderItemResponse;
import com.gadaelectronics.dto.order.OrderResponse;
import com.gadaelectronics.dto.order.UpdateOrderStatusRequest;
import com.gadaelectronics.entity.Cart;
import com.gadaelectronics.entity.CartItem;
import com.gadaelectronics.entity.Order;
import com.gadaelectronics.entity.OrderItem;
import com.gadaelectronics.entity.OrderStatus;
import com.gadaelectronics.entity.Product;
import com.gadaelectronics.entity.User;
import com.gadaelectronics.exception.BadRequestException;
import com.gadaelectronics.exception.NotFoundException;
import com.gadaelectronics.repository.CartRepository;
import com.gadaelectronics.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CurrentUserService currentUserService;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createFromCart() {
        User user = currentUserService.requireUser();
        Cart cart = cartRepository.findByUserId(user.getId()).orElseThrow(() -> new NotFoundException("Cart not found"));
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        List<OrderItem> items = cart.getItems().stream().map(ci -> toOrderItem(order, ci)).toList();
        order.getItems().clear();
        order.getItems().addAll(items);

        BigDecimal total = items.stream().map(this::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> myOrders(Pageable pageable) {
        User user = currentUserService.requireUser();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> adminOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found"));
        order.setStatus(request.status());
        return toResponse(orderRepository.save(order));
    }

    private OrderItem toOrderItem(Order order, CartItem cartItem) {
        Product product = cartItem.getProduct();
        return OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(cartItem.getQuantity())
                .price(product.getPrice())
                .build();
    }

    OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream().map(this::toItemResponse).toList();
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items);
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        Product p = item.getProduct();
        BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderItemResponse(
                p.getId(),
                p.getName(),
                p.getBrand(),
                item.getPrice(),
                item.getQuantity(),
                lineTotal);
    }

    private BigDecimal lineTotal(OrderItem item) {
        return item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}

