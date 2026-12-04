package com.sonora.service;

import com.sonora.exception.AcessoNegadoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Musica;
import com.sonora.repository.MusicaRepository;
import com.sonora.repository.ProgressoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MusicaService {

    private final MusicaRepository musicaRepository;
    private final ProgressoRepository progressoRepository;
    private final MembroService membroService;

    public Musica cadastrar(Long areaId, Long usuarioId, Musica musica) {
        membroService.buscar(areaId, usuarioId);
        musica.setId(null);
        musica.setAreaDeTrabalhoId(areaId);
        musica.setCadastradaPorId(usuarioId);
        return musicaRepository.save(musica);
    }

    public List<Musica> listar(Long areaId, Long usuarioId) {
        boolean administrador = membroService.ehAdministrador(areaId, usuarioId);
        return musicaRepository.findByAreaDeTrabalhoId(areaId)
                .stream()
                .filter(musica -> administrador || musica.isPublica() || musica.getCadastradaPorId().equals(usuarioId))
                .toList();
    }

    public Musica buscar(String id) {
        return musicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Musica nao encontrada: " + id));
    }

    public Musica atualizar(String id, Musica dados) {
        Musica musica = buscar(id);
        musica.setNome(dados.getNome());
        musica.setDescricao(dados.getDescricao());
        musica.setTom(dados.getTom());
        return musicaRepository.save(musica);
    }

    public Musica atualizarLetra(String id, String letra) {
        Musica musica = buscar(id);
        musica.setLetra(letra);
        return musicaRepository.save(musica);
    }

    public Musica alterarPrivacidade(String id, Long usuarioId, boolean publica) {
        Musica musica = buscar(id);
        boolean administrador = membroService.ehAdministrador(musica.getAreaDeTrabalhoId(), usuarioId);
        boolean autor = musica.getCadastradaPorId().equals(usuarioId);
        if (!administrador && !autor) {
            throw new AcessoNegadoException("Apenas o administrador ou quem cadastrou a musica pode alterar a privacidade");
        }
        musica.setPublica(publica);
        return musicaRepository.save(musica);
    }

    @Transactional
    public void remover(String id) {
        buscar(id);
        progressoRepository.deleteByMusicaId(id);
        musicaRepository.deleteById(id);
    }
}
