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
public class Colecao {

    @Id
    private String id;
    private Long areaDeTrabalhoId;
    private String titulo;
    private List<String> musicaIds = new ArrayList<>();
}
