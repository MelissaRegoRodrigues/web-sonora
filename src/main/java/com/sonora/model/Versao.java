package com.sonora.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Versao {

    private String id;
    private String nomeArquivo;
    private String caminhoArquivo;
    private LocalDateTime dataEnvio;
    private List<Comentario> comentarios = new ArrayList<>();
}
