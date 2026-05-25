package com.cart.service;

import com.cart.dto.AddToCartRequest;
import com.cart.entity.CartItem;
import com.cart.entity.CartMaster;
import com.cart.repository.CartItemRepository;
import com.cart.repository.CartMasterRepository;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMasterRepository masterRepository;
    private final CartItemRepository itemRepository;

    // ADD TO CART
    @Transactional
    public CartMaster addToCart(
            AddToCartRequest request) {

        // FIND CUSTOMER CART
        CartMaster cart = masterRepository

                .findByCustomerId(
                        request.getCustomerId())

                .orElse(null);

        // CREATE NEW CART IF NOT EXISTS
        if (cart == null) {

            cart = CartMaster.builder()
                    .customerId(request.getCustomerId())
                    .customerName(request.getCustomerName())
                    .createdAt(LocalDateTime.now())
                    .totalAmount(0.0)
                    .totalItems(0)
                    .cartItems(new ArrayList<>())
                    .build();
            // IMPORTANT
            // SAVE FIRST
            cart = masterRepository.save(cart);
        }

        // CHECK PRODUCT ALREADY EXISTS IN CART
        Optional<CartItem> existingItem =
                itemRepository.findByCartMasterAndProductId(cart, request.getProductId());

        // PRODUCT ALREADY EXISTS
        if (existingItem.isPresent()) {

            CartItem item = existingItem.get();
            // UPDATE QUANTITY
            item.setQuantity(
                    item.getQuantity()
                            + request.getQuantity());

            // UPDATE TOTAL PRICE
            item.setTotalPrice(
                    item.getQuantity()
                            * item.getUnitPrice());

        } else {

            // CREATE NEW CART ITEM
            CartItem item = CartItem.builder()

                    .productId(request.getProductId())

                    .productName(request.getProductName())

                    .category(request.getCategory())

                    .brand(request.getBrand())

                    .quantity(request.getQuantity())

                    .unitPrice(request.getUnitPrice())

                    .totalPrice(
                            request.getQuantity()
                                    * request.getUnitPrice())

                    .build();

            // IMPORTANT
            addCartItem(cart, item);
        }

        // RECALCULATE CART
        recalculateCart(cart);
        return masterRepository.save(cart);
    }

    // GET CART
    public CartMaster getCart(
            String customerId) {

        return masterRepository
                .findByCustomerId(customerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart Not Found"));
    }

    // UPDATE QUANTITY
    @Transactional
    public CartMaster updateQuantity(
            Long cartItemId,
            Integer quantity) {

        CartItem item = itemRepository

                .findById(cartItemId)

                .orElseThrow(() ->

                        new RuntimeException(
                                "Cart Item Not Found"));

        item.setQuantity(quantity);
        item.setTotalPrice(
                item.getUnitPrice() * quantity);
        CartMaster cart = item.getCartMaster();
        recalculateCart(cart);
        return masterRepository.save(cart);
    }

    // REMOVE ITEM
    @Transactional
    public void removeItem(Long cartItemId) {

        CartItem item = itemRepository

                .findById(cartItemId)

                .orElseThrow(() ->

                        new RuntimeException(
                                "Cart Item Not Found"));

        CartMaster cart = item.getCartMaster();
        cart.getCartItems().remove(item);
        itemRepository.delete(item);
        recalculateCart(cart);
        masterRepository.save(cart);
    }

    // HELPER METHOD
    private void addCartItem(
            CartMaster cart,
            CartItem item) {

        cart.getCartItems().add(item);
        item.setCartMaster(cart);
    }

    // RECALCULATE CART
    private void recalculateCart(
            CartMaster cart) {

        double totalAmount = cart.getCartItems()
                .stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();

        cart.setTotalAmount(totalAmount);
        cart.setTotalItems(
                cart.getCartItems().size());
    }


    @Transactional
    public void clearCart(String customerId) {

        CartMaster cart = masterRepository

                .findByCustomerId(customerId)

                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart Not Found"));

        masterRepository.delete(cart);
    }
}