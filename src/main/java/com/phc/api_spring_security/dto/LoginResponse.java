package com.phc.api_spring_security.dto;

public record LoginResponse(String accessToken, Long expiresIn) {
}
