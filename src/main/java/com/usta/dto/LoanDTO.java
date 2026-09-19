package com.usta.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LoanDTO(
        @NotNull(message = "El ID del equipo es obligatorio")
        Long equipmentId,

        @NotNull(message = "El ID del estudiante es obligatorio")
        Long studentId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor o igual a 1")
        Integer quantity
) {}
