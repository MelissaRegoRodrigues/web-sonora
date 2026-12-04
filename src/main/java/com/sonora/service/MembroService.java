package com.sonora.service;

import com.sonora.exception.AcessoNegadoException;
import com.sonora.exception.ConflitoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.model.Membro;
import com.sonora.model.Papel;
import com.sonora.repository.MembroRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MembroService {

    private final MembroRepository membroRepository;

    public List<Membro> listar(Long areaId) {
        return membroRepository.findByAreaDeTrabalhoId(areaId);
    }

    public Membro buscar(Long areaId, Long usuarioId) {
        return membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(areaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuario " + usuarioId + " nao e membro da area de trabalho " + areaId));
    }

    public Membro alterarPapel(Long areaId, Long usuarioId, Papel novoPapel, Long solicitanteId) {
        exigirAdministrador(areaId, solicitanteId);
        Membro membro = buscar(areaId, usuarioId);

        boolean perdendoAdmin = membro.getPapel() == Papel.ADMINISTRADOR && novoPapel == Papel.INTEGRANTE;
        boolean unicoAdmin = membroRepository.countByAreaDeTrabalhoIdAndPapel(areaId, Papel.ADMINISTRADOR) == 1;
        if (perdendoAdmin && unicoAdmin) {
            throw new ConflitoException("A area de trabalho precisa de pelo menos um administrador");
        }

        membro.setPapel(novoPapel);
        return membroRepository.save(membro);
    }

    public void remover(Long areaId, Long usuarioId, Long solicitanteId) {
        exigirAdministrador(areaId, solicitanteId);
        if (usuarioId.equals(solicitanteId)) {
            throw new ConflitoException("O administrador nao pode remover a si mesmo");
        }
        Membro membro = buscar(areaId, usuarioId);
        membroRepository.delete(membro);
    }

    public boolean ehAdministrador(Long areaId, Long usuarioId) {
        Membro membro = buscar(areaId, usuarioId);
        return membro.getPapel() == Papel.ADMINISTRADOR;
    }

    private void exigirAdministrador(Long areaId, Long usuarioId) {
        Membro membro = membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(areaId, usuarioId)
                .orElseThrow(() -> new AcessoNegadoException("Usuario nao faz parte da area de trabalho"));
        if (membro.getPapel() != Papel.ADMINISTRADOR) {
            throw new AcessoNegadoException("Apenas administradores podem executar esta acao");
        }
    }
}
