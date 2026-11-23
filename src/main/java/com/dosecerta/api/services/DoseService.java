package com.dosecerta.api.services;

import com.dosecerta.api.models.DoseEntity;
import com.dosecerta.api.models.StatusDose;
import com.dosecerta.api.repositories.DoseRepository;

import java.time.LocalDateTime;

public class DoseService {

    private static final long MINUTOS_ADIAMENTO_PADRAO = 15L;

    private final DoseRepository doseRepository;

    public DoseService(DoseRepository doseRepository) {
        this.doseRepository = doseRepository;
    }

    public void registrarDoseTomada(Long doseId) {
        DoseEntity dose = buscarDoseObrigatoria(doseId);
        dose.setStatus(StatusDose.CONCLUIDA);
        dose.setHorarioTomado(LocalDateTime.now());
        doseRepository.save(dose);
    }

    public void adiarDose(Long doseId) {
        DoseEntity dose = buscarDoseObrigatoria(doseId);
        dose.setStatus(StatusDose.ADIADA);
        dose.setHorarioProgramado(calcularNovoHorarioProgramado(dose));
        doseRepository.save(dose);
    }

    private DoseEntity buscarDoseObrigatoria(Long doseId) {
        return doseRepository.findById(doseId)
                .orElseThrow(() -> new IllegalArgumentException("Dose nao encontrada"));
    }

    private LocalDateTime calcularNovoHorarioProgramado(DoseEntity dose) {
        return dose.getHorarioProgramado().plusMinutes(MINUTOS_ADIAMENTO_PADRAO);
    }
}
