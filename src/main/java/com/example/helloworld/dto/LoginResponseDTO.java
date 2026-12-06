package com.example.helloworld.dto;

public record LoginResponseDTO(
        String token,
        String tokenType
) {
}