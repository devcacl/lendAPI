package com.usta.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipmentDTO(
        @NotBlank(message = "El código del equipo es obligatorio")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String code,

        @NotBlank(message = "El nombre del equipo es obligatorio")
        @Size(max = 150, message = "Máximo 150 caracteres")
        String name,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock debe ser mayor o igual a 0")
        Integer stock
) {}
