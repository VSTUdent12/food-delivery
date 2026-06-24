package com.fooddelivery.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RestaurantRequest {
    @NotBlank
    private String name;
    private String address;
    private String cuisine;

    @DecimalMin("0.0") @DecimalMax("5.0")
    private Double rating = 0.0;
}
