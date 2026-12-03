package com.dosecerta.api.services;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.repositories.ReceitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReceitaService {

    private static final List<String> EXTENSOES_PERMITIDAS = List.of(".jpg", ".jpeg", ".png");
    private static final String MENSAGEM_FORMATO_INVALIDO = "Formato de imagem invalido. Use JPG, JPEG ou PNG";
    private static final String MENSAGEM_PACIENTE_INVALIDO = "Paciente invalido";
    private static final String MENSAGEM_RECEITA_NAO_ENCONTRADA = "Nenhuma receita fixada encontrada para o paciente";

    private final ReceitaRepository receitaRepository;

    public ReceitaService(ReceitaRepository receitaRepository) {
        this.receitaRepository = receitaRepository;
    }

    @Transactional
    public ReceitaEntity fixarReceita(Long pacienteId, String urlImagem) {
        validarPaciente(pacienteId);
        validarFormatoImagem(urlImagem);
        desfixarReceitaAnterior(pacienteId);
        return receitaRepository.save(criarReceitaFixada(pacienteId, urlImagem));
    }

    public ReceitaEntity obterReceitaFixada(Long pacienteId) {
        validarPaciente(pacienteId);
        return receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)
                .orElseThrow(() -> new ReceitaNaoEncontradaException(MENSAGEM_RECEITA_NAO_ENCONTRADA));
    }

    private void validarPaciente(Long pacienteId) {
        if (pacienteId == null) {
            throw new IllegalArgumentException(MENSAGEM_PACIENTE_INVALIDO);
        }
    }

    private void validarFormatoImagem(String urlImagem) {
        if (urlImagem == null || urlImagem.isBlank()) {
            throw new IllegalArgumentException(MENSAGEM_FORMATO_INVALIDO);
        }
        String caminho = removerParametros(urlImagem.trim()).toLowerCase();
        boolean formatoValido = EXTENSOES_PERMITIDAS.stream().anyMatch(caminho::endsWith);
        if (!formatoValido) {
            throw new IllegalArgumentException(MENSAGEM_FORMATO_INVALIDO);
        }
    }

    // Ignora "?token=..." e "#pagina" para olhar só a extensão do arquivo
    private String removerParametros(String url) {
        int fim = url.length();
        int consulta = url.indexOf('?');
        int fragmento = url.indexOf('#');
        if (consulta >= 0) fim = Math.min(fim, consulta);
        if (fragmento >= 0) fim = Math.min(fim, fragmento);
        return url.substring(0, fim);
    }

    private void desfixarReceitaAnterior(Long pacienteId) {
        receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId).ifPresent(anterior -> {
            anterior.setFixada(false);
            receitaRepository.save(anterior);
        });
    }

    private ReceitaEntity criarReceitaFixada(Long pacienteId, String urlImagem) {
        ReceitaEntity receita = new ReceitaEntity();
        receita.setPacienteId(pacienteId);
        receita.setUrlImagem(urlImagem);
        receita.setFixada(true);
        receita.setDataUpload(LocalDateTime.now());
        return receita;
    }
}