
package com.example.temperocaseiroapi.service;

import com.example.temperocaseiroapi.model.AnexoDenuncia;
import com.example.temperocaseiroapi.model.Denuncias;
import com.example.temperocaseiroapi.repository.AnexoDenunciaRepository;
import com.example.temperocaseiroapi.repository.DenunciasRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class AnexoDenunciaService {

    private final DenunciasRepository denunciasRepository;
    private final AnexoDenunciaRepository anexoRepository;

    private final Path pastaAnexos = Path.of(
            System.getProperty("user.home"),
            ".tempero-caseiro",
            "anexos"
    );

    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "audio/mpeg", ".mp3",
            "audio/wav", ".wav",
            "audio/ogg", ".ogg",
            "audio/mp4", ".m4a",
            "video/mp4", ".mp4",
            "video/webm", ".webm",
            "video/3gpp", ".3gp"
    );

    public AnexoDenunciaService(
            DenunciasRepository denunciasRepository,
            AnexoDenunciaRepository anexoRepository) {

        this.denunciasRepository = denunciasRepository;
        this.anexoRepository = anexoRepository;
    }

    public Long salvarAnexo(Long denunciaId, MultipartFile arquivo) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Não autenticado");
        }

        Denuncias denuncia = denunciasRepository.findById(denunciaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Denúncia não encontrada"));

        // Impede anexar arquivos à denúncia de outra pessoa
        String emailAutenticado = auth.getName();

        if (!denuncia.getUsuario().getEmail()
                .equalsIgnoreCase(emailAutenticado)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Acesso negado");
        }

        if ("excluido".equalsIgnoreCase(
                denuncia.getUsuario().getStatusConta())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Conta desativada");
        }

        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Arquivo vazio");
        }

        if (arquivo.getSize() > 15L * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Arquivo maior que 15 MB");
        }

        String mime = arquivo.getContentType();
        String extensao = EXTENSOES.get(mime);

        if (extensao == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formato de arquivo não permitido");
        }

        String tipoMidia;

        if (mime.startsWith("image/")) {
            tipoMidia = "foto";
        } else if (mime.startsWith("audio/")) {
            tipoMidia = "audio";
        } else {
            tipoMidia = "video";
        }

        Path destino = null;

        try {
            Files.createDirectories(pastaAnexos);

            String nomeGerado = UUID.randomUUID() + extensao;
            destino = pastaAnexos.resolve(nomeGerado);

            try (InputStream entrada = arquivo.getInputStream()) {
                Files.copy(
                        entrada,
                        destino,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            AnexoDenuncia anexo = new AnexoDenuncia();
            anexo.setDenuncia(denuncia);
            anexo.setTipoMidia(tipoMidia);
            anexo.setNomeArquivo(nomeGerado);
            anexo.setTipoConteudo(mime);
            anexo.setCaminhoArquivo(destino.toString());

            return anexoRepository.save(anexo).getId();

        } catch (Exception e) {

            // Evita deixar arquivo órfão se o registro falhar
            if (destino != null) {
                try {
                    Files.deleteIfExists(destino);
                } catch (IOException ignored) {
                }
            }

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Falha ao salvar anexo");
        }
    }
}
