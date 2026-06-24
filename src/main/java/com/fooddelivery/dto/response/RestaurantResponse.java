package com.fooddelivery.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String cuisine;
    private Double rating;
    private Boolean active;
    private LocalDateTime createdAt;
    private String createdBy;
}
