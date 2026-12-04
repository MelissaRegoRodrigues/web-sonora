package com.sonora.service;

import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Colecao;
import com.sonora.repository.ColecaoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ColecaoService {

    private final ColecaoRepository colecaoRepository;

    public Colecao criar(Long areaId, Colecao colecao) {
        colecao.setId(null);
        colecao.setAreaDeTrabalhoId(areaId);
        return colecaoRepository.save(colecao);
    }

    public List<Colecao> listar(Long areaId) {
        return colecaoRepository.findByAreaDeTrabalhoId(areaId);
    }

    public Colecao buscar(String id) {
        return colecaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colecao nao encontrada: " + id));
    }

    public Colecao renomear(String id, String titulo) {
        Colecao colecao = buscar(id);
        colecao.setTitulo(titulo);
        return colecaoRepository.save(colecao);
    }

    public Colecao adicionarMusica(String id, String musicaId) {
        Colecao colecao = buscar(id);
        if (!colecao.getMusicaIds().contains(musicaId)) {
            colecao.getMusicaIds().add(musicaId);
        }
        return colecaoRepository.save(colecao);
    }

    public Colecao removerMusica(String id, String musicaId) {
        Colecao colecao = buscar(id);
        colecao.getMusicaIds().remove(musicaId);
        return colecaoRepository.save(colecao);
    }

    public void excluir(String id) {
        buscar(id);
        colecaoRepository.deleteById(id);
    }
}
