package com.sonora.repository;

import com.sonora.model.Membro;
import com.sonora.model.Papel;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembroRepository extends JpaRepository<Membro, Long> {

    List<Membro> findByAreaDeTrabalhoId(Long areaDeTrabalhoId);

    List<Membro> findByUsuarioId(Long usuarioId);

    Optional<Membro> findByAreaDeTrabalhoIdAndUsuarioId(Long areaDeTrabalhoId, Long usuarioId);

    long countByAreaDeTrabalhoIdAndPapel(Long areaDeTrabalhoId, Papel papel);

    void deleteByAreaDeTrabalhoId(Long areaDeTrabalhoId);
}
