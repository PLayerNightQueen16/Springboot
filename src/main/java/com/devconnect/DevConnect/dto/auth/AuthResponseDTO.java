package com.devconnect.DevConnect.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class AuthResponseDTO {

    private Long userId;
    private String email;
    private String role;
    private String message;

    public static AuthResponseDTO of(Long userId, String email, String role, String message) {
        AuthResponseDTO authResponseDTO = new AuthResponseDTO();
        authResponseDTO.userId = userId;
        authResponseDTO.email = email;
        authResponseDTO.role = role;
        authResponseDTO.message = message;
        return authResponseDTO;
    }
}
