package com.sonora.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComentarioRequest(
        @NotBlank(message = "Escreva o comentário")
        @Size(max = 1000, message = "O comentário deve ter no máximo 1.000 caracteres")
        String texto,

        @Min(value = 0, message = "O momento no áudio não pode ser negativo")
        Integer momentoEmSegundos) {
}
