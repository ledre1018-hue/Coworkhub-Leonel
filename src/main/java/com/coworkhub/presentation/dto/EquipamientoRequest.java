package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear o actualizar un equipamiento")
public record EquipamientoRequest(
		@Schema(description = "Nombre único del equipamiento (RN-11)", example = "Televisor 55\"", maxLength = 100)
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre) {
}
