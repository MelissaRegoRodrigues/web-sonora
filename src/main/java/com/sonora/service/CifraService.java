package com.sonora.service;

import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Cifra;
import com.sonora.model.Musica;
import com.sonora.repository.MusicaRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CifraService {

    private final MusicaRepository musicaRepository;
    private final MusicaService musicaService;

    public Musica adicionar(String musicaId, Cifra cifra) {
        Musica musica = musicaService.buscar(musicaId);
        cifra.setId(UUID.randomUUID().toString());
        musica.getCifras().add(cifra);
        return musicaRepository.save(musica);
    }

    public Musica editar(String musicaId, String cifraId, Cifra dados) {
        Musica musica = musicaService.buscar(musicaId);
        Cifra cifra = musica.getCifras()
                .stream()
                .filter(c -> c.getId().equals(cifraId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cifra nao encontrada: " + cifraId));
        cifra.setInstrumento(dados.getInstrumento());
        cifra.setConteudo(dados.getConteudo());
        return musicaRepository.save(musica);
    }

    public Musica remover(String musicaId, String cifraId) {
        Musica musica = musicaService.buscar(musicaId);
        musica.getCifras().removeIf(c -> c.getId().equals(cifraId));
        return musicaRepository.save(musica);
    }
}
