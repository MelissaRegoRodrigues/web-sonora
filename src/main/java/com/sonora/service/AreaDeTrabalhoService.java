package com.sonora.service;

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

    @Transactional
    public AreaDeTrabalho criar(AreaDeTrabalho area, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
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

    public AreaDeTrabalho buscar(Long id) {
        return areaDeTrabalhoRepository.findById(id).orElseThrow();
    }

    public Membro entrar(String codigoAcesso, Long usuarioId) {
        AreaDeTrabalho area = areaDeTrabalhoRepository.findByCodigoAcesso(codigoAcesso).orElseThrow();
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();

        if (membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(area.getId(), usuarioId).isPresent()) {
            throw new IllegalStateException("Usuario ja participa da area de trabalho");
        }

        Membro membro = new Membro();
        membro.setUsuario(usuario);
        membro.setAreaDeTrabalho(area);
        membro.setPapel(Papel.INTEGRANTE);
        return membroRepository.save(membro);
    }

    public AreaDeTrabalho atualizar(Long id, AreaDeTrabalho dados, Long usuarioId) {
        exigirAdministrador(id, usuarioId);
        AreaDeTrabalho area = buscar(id);
        area.setNome(dados.getNome());
        area.setTema(dados.getTema());
        return areaDeTrabalhoRepository.save(area);
    }

    public AreaDeTrabalho regenerarCodigo(Long id, Long usuarioId) {
        exigirAdministrador(id, usuarioId);
        AreaDeTrabalho area = buscar(id);
        area.setCodigoAcesso(gerarCodigo());
        return areaDeTrabalhoRepository.save(area);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId, boolean confirmado) {
        AreaDeTrabalho area = buscar(id);
        if (!confirmado) {
            throw new IllegalStateException("Exclusao precisa de confirmacao explicita");
        }
        if (!area.getProprietario().getId().equals(usuarioId)) {
            throw new IllegalStateException("Apenas o proprietario pode excluir a area de trabalho");
        }

        progressoRepository.deleteByAreaDeTrabalhoId(id);
        musicaRepository.deleteByAreaDeTrabalhoId(id);
        colecaoRepository.deleteByAreaDeTrabalhoId(id);
        membroRepository.deleteByAreaDeTrabalhoId(id);
        areaDeTrabalhoRepository.deleteById(id);
    }

    private void exigirAdministrador(Long areaId, Long usuarioId) {
        Membro membro = membroRepository.findByAreaDeTrabalhoIdAndUsuarioId(areaId, usuarioId).orElseThrow();
        if (membro.getPapel() != Papel.ADMINISTRADOR) {
            throw new IllegalStateException("Apenas administradores podem executar esta acao");
        }
    }

    private String gerarCodigo() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
