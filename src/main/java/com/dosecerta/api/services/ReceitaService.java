package com.dosecerta.api.services;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.repositories.ReceitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Locale;

@Service
public class ReceitaService {

    private static final String ERRO_FORMATO = "Formato de imagem invalido. Use JPG, JPEG ou PNG";
    private static final int TAMANHO_MAXIMO_IMAGEM = 5 * 1024 * 1024;
    private static final long PIXELS_MAXIMOS = 40_000_000L;
    private final ReceitaRepository receitaRepository;

    public ReceitaService(ReceitaRepository receitaRepository) {
        this.receitaRepository = receitaRepository;
    }

    @Transactional
    public ReceitaEntity fixarReceita(Long pacienteId, String urlImagem) {
        validarPaciente(pacienteId);
        validarImagem(urlImagem);

        return salvarReceita(pacienteId, urlImagem.trim(), null, null);
    }

    @Transactional
    public ReceitaEntity fixarReceita(Long pacienteId, byte[] imagem) {
        validarPaciente(pacienteId);
        String tipoImagem = validarImagem(imagem);
        return salvarReceita(pacienteId, null, imagem.clone(), tipoImagem);
    }

    private ReceitaEntity salvarReceita(
            Long pacienteId,
            String urlImagem,
            byte[] imagem,
            String tipoImagem
    ) {
        receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId).ifPresent(atual -> {
            atual.setFixada(false);
            receitaRepository.save(atual);
        });

        ReceitaEntity receita = new ReceitaEntity();
        receita.setPacienteId(pacienteId);
        receita.setUrlImagem(urlImagem);
        receita.setImagem(imagem);
        receita.setTipoImagem(tipoImagem);
        receita.setFixada(true);
        receita.setDataUpload(LocalDateTime.now());
        return receitaRepository.save(receita);
    }

    @Transactional(readOnly = true)
    public ReceitaEntity obterReceitaFixada(Long pacienteId) {
        validarPaciente(pacienteId);
        return receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)
                .orElseThrow(() -> new ReceitaNaoEncontradaException(
                        "Nenhuma receita fixada encontrada para o paciente"));
    }

    private void validarPaciente(Long pacienteId) {
        if (pacienteId == null || pacienteId <= 0) {
            throw new IllegalArgumentException("Paciente invalido");
        }
    }

    private void validarImagem(String urlImagem) {
        if (urlImagem == null || urlImagem.isBlank()) {
            throw new IllegalArgumentException(ERRO_FORMATO);
        }
        String caminho = urlImagem.trim().split("[?#]", 2)[0];
        int inicioNome = caminho.lastIndexOf('/') + 1;
        int ponto = caminho.lastIndexOf('.');
        if (ponto < inicioNome || ponto == caminho.length() - 1) {
            throw new IllegalArgumentException(ERRO_FORMATO);
        }
        String extensao = caminho.substring(ponto + 1).toLowerCase(Locale.ROOT);
        if (!extensao.equals("jpg") && !extensao.equals("jpeg") && !extensao.equals("png")) {
            throw new IllegalArgumentException(ERRO_FORMATO);
        }
    }

    private String validarImagem(byte[] imagem) {
        if (imagem == null || imagem.length == 0) {
            throw new IllegalArgumentException(ERRO_FORMATO);
        }
        if (imagem.length > TAMANHO_MAXIMO_IMAGEM) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(imagem))) {
            if (input == null) {
                throw new IllegalArgumentException(ERRO_FORMATO);
            }
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(input);
            if (!leitores.hasNext()) {
                throw new IllegalArgumentException(ERRO_FORMATO);
            }

            ImageReader leitor = leitores.next();
            try {
                leitor.setInput(input, true, true);
                String formato = leitor.getFormatName().toLowerCase(Locale.ROOT);
                if (!formato.equals("jpg") && !formato.equals("jpeg") && !formato.equals("png")) {
                    throw new IllegalArgumentException(ERRO_FORMATO);
                }
                int largura = leitor.getWidth(0);
                int altura = leitor.getHeight(0);
                if (largura <= 0 || altura <= 0 || (long) largura * altura > PIXELS_MAXIMOS) {
                    throw new IllegalArgumentException("Dimensoes da imagem invalidas");
                }
                return formato.equals("png") ? "image/png" : "image/jpeg";
            } finally {
                leitor.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException(ERRO_FORMATO, e);
        }
    }
}
