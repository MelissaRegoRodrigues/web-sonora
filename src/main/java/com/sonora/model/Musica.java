package com.sonora.model;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Musica {

    @Id
    private String id;
    private Long areaDeTrabalhoId;
    private Long cadastradaPorId;
    private String nome;
    private String descricao;
    private String tom;
    private String letra;
    private boolean publica;
    private List<Cifra> cifras = new ArrayList<>();
    private List<Versao> versoes = new ArrayList<>();
}
