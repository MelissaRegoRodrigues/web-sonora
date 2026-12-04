package com.sonora.service;

import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.EstadoProgresso;
import com.sonora.model.Musica;
import com.sonora.model.Progresso;
import com.sonora.repository.AreaDeTrabalhoRepository;
import com.sonora.repository.ProgressoRepository;
import com.sonora.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProgressoService {

    private final ProgressoRepository progressoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AreaDeTrabalhoRepository areaDeTrabalhoRepository;
    private final MusicaService musicaService;

    public Progresso atualizar(String musicaId, Long usuarioId, EstadoProgresso estado) {
        Musica musica = musicaService.buscar(musicaId);

        Progresso progresso = progressoRepository.findByMusicaIdAndUsuarioId(musicaId, usuarioId)
                .orElseGet(Progresso::new);
        progresso.setMusicaId(musicaId);
        progresso.setUsuario(usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + usuarioId)));
        progresso.setAreaDeTrabalho(areaDeTrabalhoRepository.findById(musica.getAreaDeTrabalhoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Area de trabalho nao encontrada: " + musica.getAreaDeTrabalhoId())));
        progresso.setEstado(estado);
        return progressoRepository.save(progresso);
    }

    public Progresso buscar(String musicaId, Long usuarioId) {
        return progressoRepository.findByMusicaIdAndUsuarioId(musicaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Progresso nao encontrado para a musica " + musicaId + " e o usuario " + usuarioId));
    }

    public List<Progresso> listarDaMusica(String musicaId) {
        return progressoRepository.findByMusicaId(musicaId);
    }
}
