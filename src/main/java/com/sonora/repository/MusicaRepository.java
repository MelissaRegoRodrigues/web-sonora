package com.sonora.repository;

import com.sonora.model.Musica;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MusicaRepository extends MongoRepository<Musica, String> {

    List<Musica> findByAreaDeTrabalhoId(Long areaDeTrabalhoId);

    void deleteByAreaDeTrabalhoId(Long areaDeTrabalhoId);
}
