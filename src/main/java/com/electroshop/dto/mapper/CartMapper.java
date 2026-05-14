package com.electroshop.dto.mapper;

import com.electroshop.dto.response.CartItemResponse;
import com.electroshop.dto.response.CartResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.CartItem;
import com.electroshop.entity.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CartMapper {

    @Mapping(target = "items", source = "items")
    @Mapping(target = "totalPrice", source = "items", qualifiedByName = "calcTotalPrice")
    @Mapping(target = "totalItems", source = "items", qualifiedByName = "calcTotalItems")
    CartResponse toResponse(Cart cart);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productPrice", source = "product.price")
    @Mapping(target = "productImage", source = "product.images", qualifiedByName = "firstImage")
    @Mapping(target = "subtotal", expression = "java(cartItem.getProduct().getPrice().multiply(java.math.BigDecimal.valueOf(cartItem.getQuantity())))")
    CartItemResponse toItemResponse(CartItem cartItem);

    @Named("calcTotalPrice")
    default BigDecimal calcTotalPrice(List<CartItem> items) {
        if (items == null) return BigDecimal.ZERO;
        return items.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Named("calcTotalItems")
    default Integer calcTotalItems(List<CartItem> items) {
        if (items == null) return 0;
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    @Named("firstImage")
    default String firstImage(List<ProductImage> images) {
        if (images == null || images.isEmpty()) return null;
        return images.get(0).getImageUrl();
    }
}
