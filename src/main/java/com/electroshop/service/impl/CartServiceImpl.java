package com.electroshop.service.impl;

import com.electroshop.dto.mapper.CartMapper;
import com.electroshop.dto.request.CartItemRequest;
import com.electroshop.dto.response.CartResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.CartItem;
import com.electroshop.entity.Product;
import com.electroshop.entity.User;
import com.electroshop.exception.BadRequestException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.repository.CartItemRepository;
import com.electroshop.repository.CartRepository;
import com.electroshop.repository.ProductRepository;
import com.electroshop.repository.UserRepository;
import com.electroshop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponse getCart() {
        return cartMapper.toResponse(getOrCreateCurrentCart());
    }

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCurrentCart();
        Product product = productRepository.findByIdAndIsActiveTrue(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Quantity exceeds current stock");
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> CartItem.builder()
                        .cart(cart)
                        .product(product)
                        .quantity(0)
                        .build());
        int newQuantity = item.getQuantity() + request.getQuantity();
        if (product.getStockQuantity() < newQuantity) {
            throw new BadRequestException("Quantity exceeds current stock");
        }
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);

        return cartMapper.toResponse(getOrCreateCurrentCart());
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long itemId, CartItemRequest request) {
        Cart cart = getOrCreateCurrentCart();
        CartItem item = findCartItemInCurrentCart(itemId, cart);
        Product product = item.getProduct();
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Quantity exceeds current stock");
        }
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public void removeItem(Long itemId) {
        Cart cart = getOrCreateCurrentCart();
        CartItem item = findCartItemInCurrentCart(itemId, cart);
        cartItemRepository.delete(item);
    }

    @Override
    @Transactional
    public void clearCart() {
        Cart cart = getOrCreateCurrentCart();
        cart.getItems().clear();
    }

    private Cart getOrCreateCurrentCart() {
        User user = getCurrentUser();
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    private CartItem findCartItemInCurrentCart(Long itemId, Cart cart) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", "id", itemId));
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item", "id", itemId);
        }
        return item;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailAndIsActiveTrue(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }
}
