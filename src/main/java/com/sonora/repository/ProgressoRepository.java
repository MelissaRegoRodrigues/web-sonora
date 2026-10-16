package com.sonora.repository;

import com.sonora.model.Progresso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressoRepository extends JpaRepository<Progresso, Long> {

    Optional<Progresso> findByMusicaIdAndUsuarioId(String musicaId, Long usuarioId);

    List<Progresso> findByMusicaId(String musicaId);

    void deleteByAreaDeTrabalhoId(Long areaDeTrabalhoId);

    void deleteByMusicaId(String musicaId);
}
