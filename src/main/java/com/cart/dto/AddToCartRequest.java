package com.cart.dto;

import lombok.Data;

@Data
public class AddToCartRequest {

    private String customerId;
    private String customerName;
    private String productId;
    private String productName;
    private String category;
    private String brand;
    private Integer quantity;
    private Double unitPrice;
}
