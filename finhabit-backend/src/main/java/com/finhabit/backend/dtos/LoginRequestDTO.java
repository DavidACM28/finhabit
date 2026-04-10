package com.finhabit.backend.dtos;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "El username o email es obligatorio")
        String usernameOrEmail,
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
