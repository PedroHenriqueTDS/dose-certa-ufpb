package com.dosecerta.api.services;

import com.dosecerta.api.repositories.DoseRepository;

public class DoseService {

    private final DoseRepository doseRepository;

    public DoseService(DoseRepository doseRepository) {
        this.doseRepository = doseRepository;
    }

    public void registrarDoseTomada(Long doseId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void adiarDose(Long doseId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
