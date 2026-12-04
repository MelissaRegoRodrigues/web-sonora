package com.sonora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ColecaoRequest(
        @NotBlank(message = "Informe o nome da coleção")
        @Size(max = 70, message = "O nome da coleção deve ter no máximo 70 caracteres")
        String titulo) {
}
