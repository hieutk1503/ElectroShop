package com.electroshop.dto.mapper;

import com.electroshop.dto.response.OrderItemResponse;
import com.electroshop.dto.response.OrderResponse;
import com.electroshop.entity.Order;
import com.electroshop.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper
public interface OrderMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "customerName", source = "user.fullName")
    @Mapping(target = "orderStatus", expression = "java(order.getOrderStatus().name())")
    OrderResponse toResponse(Order order);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "subtotal", expression = "java(orderItem.getPrice().multiply(java.math.BigDecimal.valueOf(orderItem.getQuantity())))")
    OrderItemResponse toItemResponse(OrderItem orderItem);
}
