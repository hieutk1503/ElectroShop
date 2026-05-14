package com.electroshop.service;

import com.electroshop.dto.request.OrderRequest;
import com.electroshop.dto.request.UpdateOrderStatusRequest;
import com.electroshop.dto.response.OrderResponse;
import com.electroshop.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    List<OrderResponse> getMyOrders();

    OrderResponse getMyOrderById(Long id);

    PageResponse<OrderResponse> getAllOrders(Pageable pageable);

    OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request);
}
