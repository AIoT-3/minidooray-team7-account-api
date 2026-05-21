package com.nhnacademy.minidooray.dto;

import com.nhnacademy.minidooray.entity.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class UserDto {
    public record RegisterRequest(
            @NotBlank
            String userId,

            @Email
            @NotBlank
            String email,

            @NotBlank
            String password
    ) {}

    public record LoginRequest(
            @NotBlank
            String userId,

            @NotBlank
            String password
    ) {}

    public record Response( // 각 응답별로 response 생성
            Long id,
            String userId,
            String email,
            UserStatus status,
            LocalDateTime createdAt
    ) {}
}
