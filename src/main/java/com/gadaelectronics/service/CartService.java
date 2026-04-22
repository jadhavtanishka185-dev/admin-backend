package com.gadaelectronics.service;

import com.gadaelectronics.dto.cart.CartAddRequest;
import com.gadaelectronics.dto.cart.CartItemResponse;
import com.gadaelectronics.dto.cart.CartRemoveRequest;
import com.gadaelectronics.dto.cart.CartResponse;
import com.gadaelectronics.dto.cart.CartUpdateRequest;
import com.gadaelectronics.entity.Cart;
import com.gadaelectronics.entity.CartItem;
import com.gadaelectronics.entity.Product;
import com.gadaelectronics.entity.User;
import com.gadaelectronics.exception.NotFoundException;
import com.gadaelectronics.repository.CartItemRepository;
import com.gadaelectronics.repository.CartRepository;
import com.gadaelectronics.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CurrentUserService currentUserService;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartResponse add(CartAddRequest request) {
        User user = currentUserService.requireUser();
        Cart cart = cartRepository.findByUserId(user.getId()).orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));

        Product product = productRepository.findById(request.productId()).orElseThrow(() -> new NotFoundException("Product not found"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> CartItem.builder().cart(cart).product(product).quantity(0).build());
        item.setQuantity(item.getQuantity() + request.quantity());
        cartItemRepository.save(item);

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional(readOnly = true)
    public CartResponse get() {
        User user = currentUserService.requireUser();
        Cart cart = cartRepository.findByUserId(user.getId()).orElseGet(() -> Cart.builder().id(null).user(user).build());
        if (cart.getId() == null) {
            return new CartResponse(null, user.getId(), List.of(), BigDecimal.ZERO);
        }
        return toResponse(cart);
    }

    @Transactional
    public CartResponse update(CartUpdateRequest request) {
        User user = currentUserService.requireUser();
        Cart cart = cartRepository.findByUserId(user.getId()).orElseThrow(() -> new NotFoundException("Cart not found"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), request.productId())
                .orElseThrow(() -> new NotFoundException("Cart item not found"));
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    public CartResponse remove(CartRemoveRequest request) {
        User user = currentUserService.requireUser();
        Cart cart = cartRepository.findByUserId(user.getId()).orElseThrow(() -> new NotFoundException("Cart not found"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), request.productId())
                .orElseThrow(() -> new NotFoundException("Cart item not found"));
        cartItemRepository.delete(item);

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(this::toItemResponse).toList();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), cart.getUser().getId(), items, total);
    }

    private CartItemResponse toItemResponse(CartItem item) {
        Product p = item.getProduct();
        BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(
                p.getId(),
                p.getName(),
                p.getBrand(),
                p.getPrice(),
                p.getImageUrl(),
                item.getQuantity(),
                lineTotal);
    }
}

