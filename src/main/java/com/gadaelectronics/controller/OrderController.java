package com.gadaelectronics.controller;

import com.gadaelectronics.dto.order.OrderResponse;
import com.gadaelectronics.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create() {
        return orderService.createFromCart();
    }

    @GetMapping("/my")
    public Page<OrderResponse> myOrders(@PageableDefault(size = 20) Pageable pageable) {
        return orderService.myOrders(pageable);
    }
}

