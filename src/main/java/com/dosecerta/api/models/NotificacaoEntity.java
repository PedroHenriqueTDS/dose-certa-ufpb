package com.dosecerta.api.models;

import com.dosecerta.api.security.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacoes")
public class NotificacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long pacienteId;

    private LocalDateTime horarioAgendado;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 512)
    private String mensagemTelaBloqueio;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 512)
    private String nomeMedicamento;

    private boolean ocultarNome;

    private Boolean notificada = false;

    public NotificacaoEntity() {}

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

    public LocalDateTime getHorarioAgendado() {
        return horarioAgendado;
    }

    public void setHorarioAgendado(LocalDateTime horarioAgendado) {
        this.horarioAgendado = horarioAgendado;
    }

    public String getMensagemTelaBloqueio() {
        return mensagemTelaBloqueio;
    }

    public void setMensagemTelaBloqueio(String mensagemTelaBloqueio) {
        this.mensagemTelaBloqueio = mensagemTelaBloqueio;
    }

    public String getNomeMedicamento() { return nomeMedicamento; }
    public void setNomeMedicamento(String nomeMedicamento) { this.nomeMedicamento = nomeMedicamento; }

    public boolean isOcultarNome() {
        return ocultarNome;
    }

    public void setOcultarNome(boolean ocultarNome) {
        this.ocultarNome = ocultarNome;
    }

    public boolean isNotificada() { return Boolean.TRUE.equals(notificada); }
    public void setNotificada(Boolean notificada) { this.notificada = notificada; }
}
