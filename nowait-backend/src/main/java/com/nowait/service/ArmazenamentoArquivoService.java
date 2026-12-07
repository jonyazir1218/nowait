package com.nowait.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@Service
public class ArmazenamentoArquivoService {

    private final Cloudinary cloudinary;

    public ArmazenamentoArquivoService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    public String salvar(String subpasta, String nomeArquivo, byte[] conteudo) {
        try {
            String publicId = subpasta + "/" + removerExtensao(nomeArquivo);
            Map<?, ?> resultado = cloudinary.uploader().upload(conteudo, ObjectUtils.asMap(
                    "public_id", publicId,
                    "overwrite", true,
                    "resource_type", "image"
            ));
            return (String) resultado.get("secure_url");
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível enviar a imagem para o Cloudinary", e);
        }
    }

    public void remover(String subpasta, String nomeArquivo) {
        try {
            String publicId = subpasta + "/" + removerExtensao(nomeArquivo);
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível remover a imagem do Cloudinary", e);
        }
    }

    private String removerExtensao(String nomeArquivo) {
        int ponto = nomeArquivo.lastIndexOf('.');
        return ponto > 0 ? nomeArquivo.substring(0, ponto) : nomeArquivo;
    }
}
