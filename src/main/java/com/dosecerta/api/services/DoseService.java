package com.dosecerta.api.services;

import com.dosecerta.api.models.DoseEntity;
import com.dosecerta.api.models.StatusDose;
import com.dosecerta.api.repositories.DoseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoseService {

    private static final long MINUTOS_ADIAMENTO_PADRAO = 15L;

    private final DoseRepository doseRepository;

    public DoseService(DoseRepository doseRepository) {
        this.doseRepository = doseRepository;
    }

    public DoseEntity cadastrarDose(Long pacienteId, String medicamento, LocalDateTime horarioProgramado) {
        if (pacienteId == null || pacienteId <= 0) throw new IllegalArgumentException("Paciente inválido");
        if (medicamento == null || medicamento.isBlank() || medicamento.trim().length() > 120)
            throw new IllegalArgumentException("Informe um medicamento com até 120 caracteres");
        if (horarioProgramado == null || !horarioProgramado.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("O horário deve ser futuro");
        DoseEntity dose = new DoseEntity();
        dose.setPacienteId(pacienteId);
        dose.setIdMedicamento(medicamento.trim());
        dose.setHorarioProgramado(horarioProgramado);
        dose.setStatus(StatusDose.PENDENTE);
        return doseRepository.save(dose);
    }

    public List<DoseEntity> listarDoses(Long pacienteId) {
        if (pacienteId == null) throw new IllegalArgumentException("Paciente inválido");
        return doseRepository.findByPacienteIdOrderByHorarioProgramadoAsc(pacienteId);
    }

    public void registrarDoseTomada(Long doseId, Long pacienteId) {
        DoseEntity dose = buscarDoseDoPaciente(doseId, pacienteId);
        if (dose.getStatus() == StatusDose.CONCLUIDA) throw new IllegalStateException("Dose já concluída");
        dose.setStatus(StatusDose.CONCLUIDA);
        dose.setHorarioTomado(LocalDateTime.now());
        doseRepository.save(dose);
    }

    public void adiarDose(Long doseId, Long pacienteId) {
        DoseEntity dose = buscarDoseDoPaciente(doseId, pacienteId);
        if (dose.getStatus() != StatusDose.PENDENTE) throw new IllegalStateException("Somente doses pendentes podem ser adiadas");
        dose.setStatus(StatusDose.ADIADA);
        dose.setHorarioProgramado(calcularNovoHorarioProgramado(dose));
        doseRepository.save(dose);
    }

    private DoseEntity buscarDoseDoPaciente(Long doseId, Long pacienteId) {
        DoseEntity dose = doseRepository.findById(doseId)
                .orElseThrow(() -> new IllegalArgumentException("Dose nao encontrada"));
        if (pacienteId == null || !pacienteId.equals(dose.getPacienteId())) {
            throw new SecurityException("Acesso negado para esta dose");
        }
        return dose;
    }

    private LocalDateTime calcularNovoHorarioProgramado(DoseEntity dose) {
        return dose.getHorarioProgramado().plusMinutes(MINUTOS_ADIAMENTO_PADRAO);
    }
}
