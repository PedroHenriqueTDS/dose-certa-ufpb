package com.dosecerta.api.services;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.repositories.ReceitaRepository;

public class ReceitaService {

    private final ReceitaRepository receitaRepository;

    public ReceitaService(ReceitaRepository receitaRepository) {
        this.receitaRepository = receitaRepository;
    }

    public ReceitaEntity fixarReceita(Long pacienteId, String urlImagem) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public ReceitaEntity obterReceitaFixada(Long pacienteId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
