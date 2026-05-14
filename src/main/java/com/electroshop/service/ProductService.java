package com.electroshop.service;

import com.electroshop.dto.request.ProductRequest;
import com.electroshop.dto.response.PageResponse;
import com.electroshop.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    PageResponse<ProductResponse> getProducts(Pageable pageable);

    PageResponse<ProductResponse> searchProducts(String name, Long categoryId, BigDecimal minPrice,
                                                 BigDecimal maxPrice, Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(ProductRequest request, List<MultipartFile> images);

    ProductResponse updateProduct(Long id, ProductRequest request, List<MultipartFile> images);

    void deleteProduct(Long id);
}
