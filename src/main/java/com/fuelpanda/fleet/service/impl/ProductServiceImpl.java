package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.ProductRequest;
import com.fuelpanda.fleet.dto.ProductResponse;
import com.fuelpanda.fleet.entity.Product;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.ProductRepository;
import com.fuelpanda.fleet.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Product saved = productRepository.save(
            Product.builder()
                .name(request.getName())
                .unit(request.getUnit())
                .isActive(true)
                .build()
        );
        return ProductResponse.from(saved);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        product.setName(request.getName());
        product.setUnit(request.getUnit());
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    public ProductResponse getProductById(Long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    @Override
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue().stream()
                .map(ProductResponse::from)
                .toList();
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }
}
