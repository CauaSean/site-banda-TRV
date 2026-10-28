package com.torrevarsovia.api.service;

import com.torrevarsovia.api.exception.NegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class UploadService {

    @Value("${app.upload.dir:./uploads/}")
    private String uploadDir;

    private static final List<String> EXTENSOES_PERMITIDAS = Arrays.asList(".jpg", ".jpeg", ".png", ".webp");

    public String salvarImagem(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new NegocioException("Arquivo de imagem vazio ou não enviado");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        String extensao = "";
        int pontoIndex = originalFilename.lastIndexOf(".");
        if (pontoIndex >= 0) {
            extensao = originalFilename.substring(pontoIndex).toLowerCase();
        }

        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new NegocioException("Formato de imagem inválido. Formatos aceitos: JPG, JPEG, PNG, WEBP");
        }

        try {
            Path diretorio = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(diretorio)) {
                Files.createDirectories(diretorio);
            }

            String nomeArquivoUnico = UUID.randomUUID() + extensao;
            Path destino = diretorio.resolve(nomeArquivoUnico);
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            // Retorna o caminho relativo que o frontend poderá acessar via GET /uploads/{nome}
            return "/uploads/" + nomeArquivoUnico;

        } catch (IOException e) {
            throw new NegocioException("Falha ao salvar imagem no servidor: " + e.getMessage());
        }
    }
}

