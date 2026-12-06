package com.dosecerta.api.models;

import com.dosecerta.api.security.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "historico_doses")
public class DoseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long pacienteId;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 512)
    private String idMedicamento;

    private LocalDateTime horarioProgramado;

    private LocalDateTime horarioTomado;

    @Enumerated(EnumType.STRING)
    private StatusDose status;

    public DoseEntity() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getIdMedicamento() {
        return idMedicamento;
    }

    public void setIdMedicamento(String idMedicamento) {
        this.idMedicamento = idMedicamento;
    }

    public LocalDateTime getHorarioProgramado() {
        return horarioProgramado;
    }

    public void setHorarioProgramado(LocalDateTime horarioProgramado) {
        this.horarioProgramado = horarioProgramado;
    }

    public LocalDateTime getHorarioTomado() {
        return horarioTomado;
    }

    public void setHorarioTomado(LocalDateTime horarioTomado) {
        this.horarioTomado = horarioTomado;
    }

    public StatusDose getStatus() {
        return status;
    }

    public void setStatus(StatusDose status) {
        this.status = status;
    }
}
