package com.fooddelivery.dto.response;

import com.fooddelivery.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class AuthResponse {
    private String token;
    private String email;
    private String name;
    private User.Role role;
}
