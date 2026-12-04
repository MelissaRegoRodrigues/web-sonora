package com.sonora.service;

import com.sonora.dto.ColecaoRequest;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.exception.RequisicaoInvalidaException;
import com.sonora.model.Colecao;
import com.sonora.model.Musica;
import com.sonora.repository.ColecaoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ColecaoService {

    private final ColecaoRepository colecaoRepository;
    private final MembroService membroService;
    private final MusicaService musicaService;

    public Colecao criar(Long areaId, Long usuarioId, ColecaoRequest dados) {
        membroService.exigirMembro(areaId, usuarioId);
        Colecao colecao = new Colecao();
        colecao.setAreaDeTrabalhoId(areaId);
        colecao.setTitulo(dados.titulo().trim());
        return colecaoRepository.save(colecao);
    }

    public List<Colecao> listar(Long areaId, Long usuarioId) {
        membroService.exigirMembro(areaId, usuarioId);
        return colecaoRepository.findByAreaDeTrabalhoId(areaId);
    }

    public Colecao buscar(String id, Long usuarioId) {
        Colecao colecao = colecaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Coleção não encontrada: " + id));
        membroService.exigirMembro(colecao.getAreaDeTrabalhoId(), usuarioId);
        return colecao;
    }

    public Colecao renomear(String id, Long usuarioId, ColecaoRequest dados) {
        Colecao colecao = buscar(id, usuarioId);
        colecao.setTitulo(dados.titulo().trim());
        return colecaoRepository.save(colecao);
    }

    public Colecao adicionarMusica(String id, String musicaId, Long usuarioId) {
        Colecao colecao = buscar(id, usuarioId);
        Musica musica = musicaService.buscarComAcesso(musicaId, usuarioId);
        if (!musica.getAreaDeTrabalhoId().equals(colecao.getAreaDeTrabalhoId())) {
            throw new RequisicaoInvalidaException("A música pertence a outra área de trabalho");
        }
        if (!colecao.getMusicaIds().contains(musicaId)) {
            colecao.getMusicaIds().add(musicaId);
        }
        return colecaoRepository.save(colecao);
    }

    public Colecao removerMusica(String id, String musicaId, Long usuarioId) {
        Colecao colecao = buscar(id, usuarioId);
        colecao.getMusicaIds().remove(musicaId);
        return colecaoRepository.save(colecao);
    }

    public void excluir(String id, Long usuarioId) {
        buscar(id, usuarioId);
        colecaoRepository.deleteById(id);
    }
}
