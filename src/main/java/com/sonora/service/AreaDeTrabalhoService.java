package com.sonora.service;

import com.sonora.dto.AreaRequest;
import com.sonora.exception.AcessoNegadoException;
import com.sonora.exception.ConflitoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.exception.RequisicaoInvalidaException;
import com.sonora.model.AreaDeTrabalho;
import com.sonora.model.Membro;
import com.sonora.model.Papel;
import com.sonora.model.Usuario;
import com.sonora.repository.AreaDeTrabalhoRepository;
import com.sonora.repository.ColecaoRepository;
import com.sonora.repository.MembroRepository;
import com.sonora.repository.MusicaRepository;
import com.sonora.repository.ProgressoRepository;
import com.sonora.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AreaDeTrabalhoService {

    private final AreaDeTrabalhoRepository areaDeTrabalhoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MembroRepository membroRepository;
    private final ProgressoRepository progressoRepository;
    private final MusicaRepository musicaRepository;
    private final ColecaoRepository colecaoRepository;
    private final MembroService membroService;

    @Transactional
    public AreaDeTrabalho criar(AreaRequest dados, Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        AreaDeTrabalho area = new AreaDeTrabalho();
        area.setNome(dados.nome().trim());
        area.setTema(dados.tema());
        area.setProprietario(usuario);
        area.setCodigoAcesso(gerarCodigo());
        AreaDeTrabalho salva = areaDeTrabalhoRepository.save(area);

        Membro membro = new Membro();
        membro.setUsuario(usuario);
        membro.setAreaDeTrabalho(salva);
        membro.setPapel(Papel.ADMINISTRADOR);
        membroRepository.save(membro);

        return salva;
    }

    public List<AreaDeTrabalho> listarDoUsuario(Long usuarioId) {
        return membroRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(Membro::getAreaDeTrabalho)
                .toList();
    }

    public AreaDeTrabalho buscar(Long id, Long usuarioId) {
        membroService.exigirMembro(id, usuarioId);
        return buscarPorId(id);
    }

    @Transactional
    public Membro entrar(String codigoAcesso, Long usuarioId) {
        if (codigoAcesso == null || codigoAcesso.isBlank()) {
            throw new RequisicaoInvalidaException("Informe o código de acesso");
        }
        String codigo = codigoAcesso.trim().toUpperCase();
        AreaDeTrabalho area = areaDeTrabalhoRepository.findByCodigoAcesso(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhuma área de trabalho com o código de acesso: " + codigo));
        Usuario usuario = buscarUsuario(usuarioId);

        if (membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(area.getId(), usuarioId).isPresent()) {
            throw new ConflitoException("Você já participa da área de trabalho: " + area.getNome());
        }

        Membro membro = new Membro();
        membro.setUsuario(usuario);
        membro.setAreaDeTrabalho(area);
        membro.setPapel(Papel.INTEGRANTE);
        return membroRepository.save(membro);
    }

    public AreaDeTrabalho atualizar(Long id, AreaRequest dados, Long usuarioId) {
        membroService.exigirAdministrador(id, usuarioId);
        AreaDeTrabalho area = buscarPorId(id);
        area.setNome(dados.nome().trim());
        area.setTema(dados.tema());
        return areaDeTrabalhoRepository.save(area);
    }

    public AreaDeTrabalho regenerarCodigo(Long id, Long usuarioId) {
        membroService.exigirAdministrador(id, usuarioId);
        AreaDeTrabalho area = buscarPorId(id);
        area.setCodigoAcesso(gerarCodigo());
        return areaDeTrabalhoRepository.save(area);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId, boolean confirmado) {
        AreaDeTrabalho area = buscarPorId(id);
        if (!area.getProprietario().getId().equals(usuarioId)) {
            throw new AcessoNegadoException("Apenas o proprietário pode excluir a área de trabalho");
        }
        if (!confirmado) {
            throw new RequisicaoInvalidaException("A exclusão precisa de confirmação explícita");
        }

        progressoRepository.deleteByAreaDeTrabalhoId(id);
        musicaRepository.deleteByAreaDeTrabalhoId(id);
        colecaoRepository.deleteByAreaDeTrabalhoId(id);
        membroRepository.deleteByAreaDeTrabalhoId(id);
        areaDeTrabalhoRepository.deleteById(id);
    }

    private AreaDeTrabalho buscarPorId(Long id) {
        return areaDeTrabalhoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Área de trabalho não encontrada: " + id));
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId));
    }

    private String gerarCodigo() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
