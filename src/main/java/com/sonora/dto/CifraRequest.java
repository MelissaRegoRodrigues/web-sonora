package com.sonora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CifraRequest(
        @NotBlank(message = "Informe o instrumento")
        @Size(max = 60, message = "O instrumento deve ter no máximo 60 caracteres")
        String instrumento,

        @NotBlank(message = "Informe o conteúdo da cifra")
        @Size(max = 10000, message = "A cifra deve ter no máximo 10.000 caracteres")
        String conteudo) {
}
