package com.auth.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private String orderNumber;
    private Long userId;
    private String username;
    private List<OrderItemDTO> orderItems;
    private BigDecimal totalPrice;
    private String status;
    private String customerNotes;
    private LocalDateTime orderDate;
    private LocalDateTime createdAt;
}
