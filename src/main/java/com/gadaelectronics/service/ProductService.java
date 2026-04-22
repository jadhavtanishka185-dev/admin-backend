package com.gadaelectronics.service;

import com.gadaelectronics.dto.product.ProductResponse;
import com.gadaelectronics.dto.product.ProductUpsertRequest;
import com.gadaelectronics.entity.Product;
import com.gadaelectronics.exception.NotFoundException;
import com.gadaelectronics.repository.ProductRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> list(String name, String category, Pageable pageable) {
        return productRepository.search(normalize(name), normalize(category), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductUpsertRequest request) {
        Product product = Product.builder()
                .name(request.name())
                .brand(request.brand())
                .price(request.price())
                .category(request.category())
                .imageUrl(request.imageUrl())
                .description(request.description())
                .build();
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(UUID id, ProductUpsertRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        product.setName(request.name());
        product.setBrand(request.brand());
        product.setPrice(request.price());
        product.setCategory(request.category());
        product.setImageUrl(request.imageUrl());
        product.setDescription(request.description());
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Product not found");
        }
        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getBrand(),
                p.getPrice(),
                p.getCategory(),
                p.getImageUrl(),
                p.getDescription(),
                p.getCreatedAt());
    }

    private static String normalize(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

