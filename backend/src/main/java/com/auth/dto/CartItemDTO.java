package com.auth.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private Long id;
    private Long productId;
    private String productName;
    private String productEmoji;
    private BigDecimal productPrice;
    private Integer quantity;
    private BigDecimal itemTotalPrice;
    private String sugarLevel;
    private String cupSize;
    private String toppings;
    private String iceLevel;
}
