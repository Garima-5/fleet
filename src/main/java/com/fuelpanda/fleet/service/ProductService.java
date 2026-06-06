package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.ProductRequest;
import com.fuelpanda.fleet.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    ProductResponse getProductById(Long id);
    List<ProductResponse> getAllActiveProducts();
}
