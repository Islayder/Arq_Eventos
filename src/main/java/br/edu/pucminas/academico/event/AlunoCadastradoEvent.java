package br.edu.pucminas.academico.event;

import java.time.LocalDateTime;
import java.util.UUID;

public class AlunoCadastradoEvent {

    private UUID eventId;
    private UUID correlationId;
    private Long alunoId;
    private String nome;
    private String email;
    private LocalDateTime publicadoEm;
    private boolean forcarErro;

    public AlunoCadastradoEvent() {
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    public Long getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(Long alunoId) {
        this.alunoId = alunoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getPublicadoEm() {
        return publicadoEm;
    }

    public void setPublicadoEm(LocalDateTime publicadoEm) {
        this.publicadoEm = publicadoEm;
    }

    public boolean isForcarErro() {
        return forcarErro;
    }

    public void setForcarErro(boolean forcarErro) {
        this.forcarErro = forcarErro;
    }
}
