package com.auth.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Long categoryId;
    private String category;
    private String imageUrl;
    private String emoji;
    private String tags;
    private Integer isAvailable;
    private Integer isSeasonal;
    private String seasonTag;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
