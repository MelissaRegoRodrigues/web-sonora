package com.sonora.service;

import com.sonora.exception.ConflitoException;
import com.sonora.exception.RecursoNaoEncontradoException;
import com.sonora.exception.RequisicaoInvalidaException;
import com.sonora.model.Musica;
import com.sonora.model.Versao;
import com.sonora.repository.MusicaRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class VersaoService {

    private static final int MAXIMO_VERSOES = 3;
    private static final Path PASTA_UPLOADS = Paths.get("uploads");

    private final MusicaRepository musicaRepository;
    private final MusicaService musicaService;

    public Musica adicionar(String musicaId, MultipartFile arquivo) throws IOException {
        Musica musica = musicaService.buscar(musicaId);

        if (musica.getVersoes().size() >= MAXIMO_VERSOES) {
            throw new ConflitoException("A musica ja possui o maximo de " + MAXIMO_VERSOES + " versoes");
        }

        String nomeOriginal = arquivo.getOriginalFilename();
        if (nomeOriginal == null || !nomeOriginal.toLowerCase().endsWith(".mp3")) {
            throw new RequisicaoInvalidaException("Apenas arquivos MP3 sao aceitos");
        }

        Files.createDirectories(PASTA_UPLOADS);
        Path destino = PASTA_UPLOADS.resolve(UUID.randomUUID() + ".mp3");
        Files.copy(arquivo.getInputStream(), destino);

        Versao versao = new Versao();
        versao.setId(UUID.randomUUID().toString());
        versao.setNomeArquivo(nomeOriginal);
        versao.setCaminhoArquivo(destino.toString());
        versao.setDataEnvio(LocalDateTime.now());
        musica.getVersoes().add(versao);

        return musicaRepository.save(musica);
    }

    public Musica remover(String musicaId, String versaoId) throws IOException {
        Musica musica = musicaService.buscar(musicaId);
        Versao versao = buscar(musica, versaoId);
        Files.deleteIfExists(Paths.get(versao.getCaminhoArquivo()));
        musica.getVersoes().remove(versao);
        return musicaRepository.save(musica);
    }

    public Versao buscar(Musica musica, String versaoId) {
        return musica.getVersoes()
                .stream()
                .filter(v -> v.getId().equals(versaoId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Versao nao encontrada: " + versaoId));
    }
}
