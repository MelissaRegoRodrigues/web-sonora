package com.sonora.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Comentario {

    private String id;
    private Long autorId;
    private String texto;
    private Integer momentoEmSegundos;
    private LocalDateTime dataCriacao;
}
