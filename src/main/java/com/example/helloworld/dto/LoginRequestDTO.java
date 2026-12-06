package com.example.helloworld.dto;

public record LoginRequestDTO(
        String email,
        String password
) {
}