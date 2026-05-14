package com.electroshop.service.impl;

import com.electroshop.dto.mapper.ProductMapper;
import com.electroshop.dto.request.ProductRequest;
import com.electroshop.dto.response.PageResponse;
import com.electroshop.dto.response.ProductResponse;
import com.electroshop.entity.Category;
import com.electroshop.entity.Product;
import com.electroshop.entity.ProductImage;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.repository.CategoryRepository;
import com.electroshop.repository.ProductRepository;
import com.electroshop.service.FileStorageService;
import com.electroshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(Pageable pageable) {
        Page<ProductResponse> page = productRepository.findAllByIsActiveTrue(pageable)
                .map(productMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String name, Long categoryId, BigDecimal minPrice,
                                                        BigDecimal maxPrice, Pageable pageable) {
        Page<ProductResponse> page = productRepository.searchProducts(name, categoryId, minPrice, maxPrice, pageable)
                .map(productMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return productMapper.toResponse(findActiveProduct(id));
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request, List<MultipartFile> images) {
        Category category = findActiveCategory(request.getCategoryId());
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .category(category)
                .isActive(true)
                .build();
        attachImages(product, images);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request, List<MultipartFile> images) {
        Product product = findActiveProduct(id);
        Category category = findActiveCategory(request.getCategoryId());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(category);

        if (images != null && !images.isEmpty()) {
            product.getImages().clear();
            attachImages(product, images);
        }

        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = findActiveProduct(id);
        product.setIsActive(false);
        productRepository.save(product);
    }

    private Product findActiveProduct(Long id) {
        return productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    private Category findActiveCategory(Long id) {
        return categoryRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private void attachImages(Product product, List<MultipartFile> images) {
        if (images == null) {
            return;
        }
        images.stream()
                .filter(file -> file != null && !file.isEmpty())
                .map(fileStorageService::storeFile)
                .map(url -> ProductImage.builder().imageUrl(url).product(product).build())
                .forEach(product.getImages()::add);
    }
}
