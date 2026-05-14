package com.electroshop.config;

import com.electroshop.dto.mapper.CartMapper;
import com.electroshop.dto.mapper.CategoryMapper;
import com.electroshop.dto.mapper.OrderMapper;
import com.electroshop.dto.mapper.ProductMapper;
import com.electroshop.dto.mapper.UserMapper;
import com.electroshop.dto.request.CategoryRequest;
import com.electroshop.dto.response.CartItemResponse;
import com.electroshop.dto.response.CartResponse;
import com.electroshop.dto.response.CategoryResponse;
import com.electroshop.dto.response.OrderItemResponse;
import com.electroshop.dto.response.OrderResponse;
import com.electroshop.dto.response.ProductResponse;
import com.electroshop.dto.response.UserResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.CartItem;
import com.electroshop.entity.Category;
import com.electroshop.entity.Order;
import com.electroshop.entity.OrderItem;
import com.electroshop.entity.Product;
import com.electroshop.entity.ProductImage;
import com.electroshop.entity.User;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Configuration
public class MapperFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(UserMapper.class)
    public UserMapper userMapperFallback() {
        return user -> {
            if (user == null) {
                return null;
            }
            return UserResponse.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .phone(user.getPhone())
                    .address(user.getAddress())
                    .role(user.getRole() == null ? null : user.getRole().name())
                    .createdAt(user.getCreatedAt())
                    .build();
        };
    }

    @Bean
    @ConditionalOnMissingBean(CategoryMapper.class)
    public CategoryMapper categoryMapperFallback() {
        return new CategoryMapper() {
            @Override
            public CategoryResponse toResponse(Category category) {
                if (category == null) {
                    return null;
                }
                return CategoryResponse.builder()
                        .id(category.getId())
                        .name(category.getName())
                        .description(category.getDescription())
                        .createdAt(category.getCreatedAt())
                        .updatedAt(category.getUpdatedAt())
                        .build();
            }

            @Override
            public Category toEntity(CategoryRequest request) {
                if (request == null) {
                    return null;
                }
                return Category.builder()
                        .name(request.getName())
                        .description(request.getDescription())
                        .build();
            }

            @Override
            public void updateEntity(CategoryRequest request, Category category) {
                if (request == null || category == null) {
                    return;
                }
                category.setName(request.getName());
                category.setDescription(request.getDescription());
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean(ProductMapper.class)
    public ProductMapper productMapperFallback() {
        return product -> {
            if (product == null) {
                return null;
            }
            Category category = product.getCategory();
            List<String> imageUrls = product.getImages() == null
                    ? Collections.emptyList()
                    : product.getImages().stream()
                    .map(ProductImage::getImageUrl)
                    .toList();

            return ProductResponse.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .description(product.getDescription())
                    .price(product.getPrice())
                    .stockQuantity(product.getStockQuantity())
                    .categoryId(category == null ? null : category.getId())
                    .categoryName(category == null ? null : category.getName())
                    .imageUrls(imageUrls)
                    .createdAt(product.getCreatedAt())
                    .updatedAt(product.getUpdatedAt())
                    .build();
        };
    }

    @Bean
    @ConditionalOnMissingBean(CartMapper.class)
    public CartMapper cartMapperFallback() {
        return new CartMapper() {
            @Override
            public CartResponse toResponse(Cart cart) {
                if (cart == null) {
                    return null;
                }
                List<CartItemResponse> items = cart.getItems() == null
                        ? Collections.emptyList()
                        : cart.getItems().stream()
                        .map(this::toItemResponse)
                        .toList();
                BigDecimal totalPrice = items.stream()
                        .map(CartItemResponse::getSubtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                int totalItems = cart.getItems() == null
                        ? 0
                        : cart.getItems().stream().mapToInt(CartItem::getQuantity).sum();

                return CartResponse.builder()
                        .id(cart.getId())
                        .items(items)
                        .totalPrice(totalPrice)
                        .totalItems(totalItems)
                        .build();
            }

            @Override
            public CartItemResponse toItemResponse(CartItem cartItem) {
                if (cartItem == null) {
                    return null;
                }
                Product product = cartItem.getProduct();
                String image = product != null && product.getImages() != null && !product.getImages().isEmpty()
                        ? product.getImages().get(0).getImageUrl()
                        : null;
                BigDecimal price = product == null ? BigDecimal.ZERO : product.getPrice();
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                return CartItemResponse.builder()
                        .id(cartItem.getId())
                        .productId(product == null ? null : product.getId())
                        .productName(product == null ? null : product.getName())
                        .productPrice(price)
                        .productImage(image)
                        .quantity(cartItem.getQuantity())
                        .subtotal(subtotal)
                        .build();
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean(OrderMapper.class)
    public OrderMapper orderMapperFallback() {
        return new OrderMapper() {
            @Override
            public OrderResponse toResponse(Order order) {
                if (order == null) {
                    return null;
                }
                User user = order.getUser();
                List<OrderItemResponse> items = order.getOrderItems() == null
                        ? Collections.emptyList()
                        : order.getOrderItems().stream()
                        .map(this::toItemResponse)
                        .toList();

                return OrderResponse.builder()
                        .id(order.getId())
                        .userId(user == null ? null : user.getId())
                        .customerName(user == null ? null : user.getFullName())
                        .orderStatus(order.getOrderStatus() == null ? null : order.getOrderStatus().name())
                        .totalAmount(order.getTotalAmount())
                        .shippingAddress(order.getShippingAddress())
                        .phone(order.getPhone())
                        .note(order.getNote())
                        .orderItems(items)
                        .createdAt(order.getCreatedAt())
                        .updatedAt(order.getUpdatedAt())
                        .build();
            }

            @Override
            public OrderItemResponse toItemResponse(OrderItem orderItem) {
                if (orderItem == null) {
                    return null;
                }
                Product product = orderItem.getProduct();
                BigDecimal subtotal = orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
                return OrderItemResponse.builder()
                        .id(orderItem.getId())
                        .productId(product == null ? null : product.getId())
                        .productName(orderItem.getProductName())
                        .quantity(orderItem.getQuantity())
                        .price(orderItem.getPrice())
                        .subtotal(subtotal)
                        .build();
            }
        };
    }
}
