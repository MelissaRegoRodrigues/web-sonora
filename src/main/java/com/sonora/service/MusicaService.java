package com.sonora.service;

import com.sonora.dto.MusicaRequest;
import com.sonora.exception.AcessoNegadoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Musica;
import com.sonora.repository.MusicaRepository;
import com.sonora.repository.ProgressoRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MusicaService {

    private final MusicaRepository musicaRepository;
    private final ProgressoRepository progressoRepository;
    private final MembroService membroService;

    public Musica cadastrar(Long areaId, Long usuarioId, MusicaRequest dados) {
        membroService.exigirMembro(areaId, usuarioId);
        Musica musica = new Musica();
        musica.setAreaDeTrabalhoId(areaId);
        musica.setCadastradaPorId(usuarioId);
        musica.setNome(dados.nome().trim());
        musica.setDescricao(dados.descricao());
        musica.setTom(dados.tom());
        musica.setLetra(dados.letra());
        musica.setPublica(dados.publica());
        return musicaRepository.save(musica);
    }

    public List<Musica> listar(Long areaId, Long usuarioId) {
        boolean administrador = membroService.ehAdministrador(areaId, usuarioId);
        return musicaRepository.findByAreaDeTrabalhoId(areaId)
                .stream()
                .filter(musica -> administrador || musica.isPublica()
                        || Objects.equals(musica.getCadastradaPorId(), usuarioId))
                .toList();
    }

    /** Busca sem checar permissão. Uso interno; para atender o usuário use buscarComAcesso. */
    public Musica buscar(String id) {
        return musicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Música não encontrada: " + id));
    }

    /** Música que o usuário pode ver: membro da área e (pública, dele ou administrador). */
    public Musica buscarComAcesso(String id, Long usuarioId) {
        Musica musica = buscar(id);
        boolean administrador = membroService.ehAdministrador(musica.getAreaDeTrabalhoId(), usuarioId);
        boolean autor = Objects.equals(musica.getCadastradaPorId(), usuarioId);
        if (!administrador && !autor && !musica.isPublica()) {
            throw new AcessoNegadoException("Esta música é privada");
        }
        return musica;
    }

    public Musica atualizar(String id, Long usuarioId, MusicaRequest dados) {
        Musica musica = buscarComAcesso(id, usuarioId);
        musica.setNome(dados.nome().trim());
        musica.setDescricao(dados.descricao());
        musica.setTom(dados.tom());
        return musicaRepository.save(musica);
    }

    public Musica atualizarLetra(String id, Long usuarioId, String letra) {
        Musica musica = buscarComAcesso(id, usuarioId);
        musica.setLetra(letra == null ? "" : letra);
        return musicaRepository.save(musica);
    }

    public Musica alterarPrivacidade(String id, Long usuarioId, boolean publica) {
        Musica musica = buscarGerenciavel(id, usuarioId,
                "Apenas o administrador ou quem cadastrou a música pode alterar a privacidade");
        musica.setPublica(publica);
        return musicaRepository.save(musica);
    }

    @Transactional
    public void remover(String id, Long usuarioId) {
        buscarGerenciavel(id, usuarioId,
                "Apenas o administrador ou quem cadastrou a música pode excluí-la");
        progressoRepository.deleteByMusicaId(id);
        musicaRepository.deleteById(id);
    }

    private Musica buscarGerenciavel(String id, Long usuarioId, String mensagemNegado) {
        Musica musica = buscar(id);
        boolean administrador = membroService.ehAdministrador(musica.getAreaDeTrabalhoId(), usuarioId);
        boolean autor = Objects.equals(musica.getCadastradaPorId(), usuarioId);
        if (!administrador && !autor) {
            throw new AcessoNegadoException(mensagemNegado);
        }
        return musica;
    }
}
