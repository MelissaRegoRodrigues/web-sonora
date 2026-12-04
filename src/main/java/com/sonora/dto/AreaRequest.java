package com.sonora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AreaRequest(
        @NotBlank(message = "Informe o nome do espaço")
        @Size(max = 60, message = "O nome do espaço deve ter no máximo 60 caracteres")
        String nome,

        @Size(max = 30, message = "O tema deve ter no máximo 30 caracteres")
        String tema) {
}
