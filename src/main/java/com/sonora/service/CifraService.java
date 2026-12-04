package com.sonora.service;

import com.sonora.dto.CifraRequest;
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

    public Musica adicionar(String musicaId, Long usuarioId, CifraRequest dados) {
        Musica musica = musicaService.buscarComAcesso(musicaId, usuarioId);
        Cifra cifra = new Cifra();
        cifra.setId(UUID.randomUUID().toString());
        cifra.setInstrumento(dados.instrumento().trim());
        cifra.setConteudo(dados.conteudo());
        musica.getCifras().add(cifra);
        return musicaRepository.save(musica);
    }

    public Musica editar(String musicaId, String cifraId, Long usuarioId, CifraRequest dados) {
        Musica musica = musicaService.buscarComAcesso(musicaId, usuarioId);
        Cifra cifra = buscarCifra(musica, cifraId);
        cifra.setInstrumento(dados.instrumento().trim());
        cifra.setConteudo(dados.conteudo());
        return musicaRepository.save(musica);
    }

    public Musica remover(String musicaId, String cifraId, Long usuarioId) {
        Musica musica = musicaService.buscarComAcesso(musicaId, usuarioId);
        Cifra cifra = buscarCifra(musica, cifraId);
        musica.getCifras().remove(cifra);
        return musicaRepository.save(musica);
    }

    private Cifra buscarCifra(Musica musica, String cifraId) {
        return musica.getCifras()
                .stream()
                .filter(c -> c.getId().equals(cifraId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cifra não encontrada: " + cifraId));
    }
}
