package com.sonora.repository;

import com.sonora.model.AreaDeTrabalho;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaDeTrabalhoRepository extends JpaRepository<AreaDeTrabalho, Long> {

    Optional<AreaDeTrabalho> findByCodigoAcesso(String codigoAcesso);
}
