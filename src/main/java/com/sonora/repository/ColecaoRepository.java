package com.sonora.repository;

import com.sonora.model.Colecao;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ColecaoRepository extends MongoRepository<Colecao, String> {

    List<Colecao> findByAreaDeTrabalhoId(Long areaDeTrabalhoId);

    void deleteByAreaDeTrabalhoId(Long areaDeTrabalhoId);
}
