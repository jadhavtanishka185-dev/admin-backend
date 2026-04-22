package com.gadaelectronics.controller;

import com.gadaelectronics.dto.cart.CartAddRequest;
import com.gadaelectronics.dto.cart.CartRemoveRequest;
import com.gadaelectronics.dto.cart.CartResponse;
import com.gadaelectronics.dto.cart.CartUpdateRequest;
import com.gadaelectronics.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public CartResponse add(@Valid @RequestBody CartAddRequest request) {
        return cartService.add(request);
    }

    @GetMapping
    public CartResponse get() {
        return cartService.get();
    }

    @PutMapping("/update")
    public CartResponse update(@Valid @RequestBody CartUpdateRequest request) {
        return cartService.update(request);
    }

    @DeleteMapping("/remove")
    public CartResponse remove(@Valid @RequestBody CartRemoveRequest request) {
        return cartService.remove(request);
    }
}

