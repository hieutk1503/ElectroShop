package com.electroshop.service;

import com.electroshop.dto.request.CartItemRequest;
import com.electroshop.dto.response.CartResponse;

public interface CartService {

    CartResponse getCart();

    CartResponse addItem(CartItemRequest request);

    CartResponse updateItem(Long itemId, CartItemRequest request);

    void removeItem(Long itemId);

    void clearCart();
}
