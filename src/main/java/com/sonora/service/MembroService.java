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

    public List<Membro> listar(Long areaId, Long solicitanteId) {
        exigirMembro(areaId, solicitanteId);
        return membroRepository.findByAreaDeTrabalhoId(areaId);
    }

    /** Busca um membro que deve existir (404 se não existir). */
    public Membro buscar(Long areaId, Long usuarioId) {
        return membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(areaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário " + usuarioId + " não é membro da área de trabalho " + areaId));
    }

    /** Garante que o usuário autenticado faz parte da área (403 se não fizer). */
    public Membro exigirMembro(Long areaId, Long usuarioId) {
        return membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(areaId, usuarioId)
                .orElseThrow(() -> new AcessoNegadoException("Você não faz parte desta área de trabalho"));
    }

    public Membro exigirAdministrador(Long areaId, Long usuarioId) {
        Membro membro = exigirMembro(areaId, usuarioId);
        if (membro.getPapel() != Papel.ADMINISTRADOR) {
            throw new AcessoNegadoException("Apenas administradores podem executar esta ação");
        }
        return membro;
    }

    public boolean ehAdministrador(Long areaId, Long usuarioId) {
        return exigirMembro(areaId, usuarioId).getPapel() == Papel.ADMINISTRADOR;
    }

    public Membro alterarPapel(Long areaId, Long usuarioId, Papel novoPapel, Long solicitanteId) {
        exigirAdministrador(areaId, solicitanteId);
        Membro membro = buscar(areaId, usuarioId);

        boolean perdendoAdmin = membro.getPapel() == Papel.ADMINISTRADOR && novoPapel == Papel.INTEGRANTE;
        boolean unicoAdmin = membroRepository.countByAreaDeTrabalhoIdAndPapel(areaId, Papel.ADMINISTRADOR) == 1;
        if (perdendoAdmin && unicoAdmin) {
            throw new ConflitoException("A área de trabalho precisa de pelo menos um administrador");
        }

        membro.setPapel(novoPapel);
        return membroRepository.save(membro);
    }

    public void remover(Long areaId, Long usuarioId, Long solicitanteId) {
        exigirAdministrador(areaId, solicitanteId);
        if (usuarioId.equals(solicitanteId)) {
            throw new ConflitoException("O administrador não pode remover a si mesmo");
        }
        membroRepository.delete(buscar(areaId, usuarioId));
    }
}
