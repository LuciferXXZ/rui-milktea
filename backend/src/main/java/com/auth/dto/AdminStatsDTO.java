package com.auth.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminStatsDTO {
    private Long totalUsers;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private Long totalProducts;
}
