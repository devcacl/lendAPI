package com.usta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String name,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Size(max = 120, message = "Máximo 120 caracteres")
        @Email(message = "El correo debe ser válido")
        String email,

        @NotBlank(message = "El programa académico es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String program
) {}
