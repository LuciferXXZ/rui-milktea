package com.auth.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartDTO {
    private Long id;
    private Long userId;
    private String username;
    private List<CartItemDTO> cartItems;
    private BigDecimal totalPrice;
    private Integer totalQuantity;
}
