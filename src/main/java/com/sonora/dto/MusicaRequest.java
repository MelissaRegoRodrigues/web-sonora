package com.sonora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MusicaRequest(
        @NotBlank(message = "Informe o nome da música")
        @Size(max = 90, message = "O nome da música deve ter no máximo 90 caracteres")
        String nome,

        @Size(max = 180, message = "A descrição deve ter no máximo 180 caracteres")
        String descricao,

        @Size(max = 3, message = "O tom deve ter no máximo 3 caracteres")
        String tom,

        String letra,

        boolean publica) {
}
