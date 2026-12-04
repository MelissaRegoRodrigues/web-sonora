package com.sonora.service;

import com.sonora.exception.AcessoNegadoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Comentario;
import com.sonora.model.Musica;
import com.sonora.model.Versao;
import com.sonora.repository.MusicaRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComentarioService {

    private final MusicaRepository musicaRepository;
    private final MusicaService musicaService;
    private final VersaoService versaoService;

    public Musica adicionar(String musicaId, String versaoId, Long autorId, Comentario comentario) {
        Musica musica = musicaService.buscar(musicaId);
        Versao versao = versaoService.buscar(musica, versaoId);
        comentario.setId(UUID.randomUUID().toString());
        comentario.setAutorId(autorId);
        comentario.setDataCriacao(LocalDateTime.now());
        versao.getComentarios().add(comentario);
        return musicaRepository.save(musica);
    }

    public Musica editar(String musicaId, String versaoId, String comentarioId, Long autorId, Comentario dados) {
        Musica musica = musicaService.buscar(musicaId);
        Versao versao = versaoService.buscar(musica, versaoId);
        Comentario comentario = buscarDoAutor(versao, comentarioId, autorId);
        comentario.setTexto(dados.getTexto());
        comentario.setMomentoEmSegundos(dados.getMomentoEmSegundos());
        return musicaRepository.save(musica);
    }

    public Musica remover(String musicaId, String versaoId, String comentarioId, Long autorId) {
        Musica musica = musicaService.buscar(musicaId);
        Versao versao = versaoService.buscar(musica, versaoId);
        Comentario comentario = buscarDoAutor(versao, comentarioId, autorId);
        versao.getComentarios().remove(comentario);
        return musicaRepository.save(musica);
    }

    private Comentario buscarDoAutor(Versao versao, String comentarioId, Long autorId) {
        Comentario comentario = versao.getComentarios()
                .stream()
                .filter(c -> c.getId().equals(comentarioId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Comentario nao encontrado: " + comentarioId));
        if (!comentario.getAutorId().equals(autorId)) {
            throw new AcessoNegadoException("Apenas o autor pode alterar o comentario");
        }
        return comentario;
    }
}
