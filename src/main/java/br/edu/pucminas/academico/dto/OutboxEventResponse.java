package br.edu.pucminas.academico.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class OutboxEventResponse {

    private Long id;
    private UUID eventId;
    private UUID correlationId;
    private String tipoEvento;
    private String aggregateType;
    private Long aggregateId;
    private String routingKey;
    private String status;
    private int tentativasPublicacao;
    private LocalDateTime criadoEm;
    private LocalDateTime ultimaTentativaEm;
    private LocalDateTime publicadoEm;
    private String mensagemErro;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public void setAggregateType(String aggregateType) {
        this.aggregateType = aggregateType;
    }

    public Long getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(Long aggregateId) {
        this.aggregateId = aggregateId;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTentativasPublicacao() {
        return tentativasPublicacao;
    }

    public void setTentativasPublicacao(int tentativasPublicacao) {
        this.tentativasPublicacao = tentativasPublicacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public LocalDateTime getUltimaTentativaEm() {
        return ultimaTentativaEm;
    }

    public void setUltimaTentativaEm(LocalDateTime ultimaTentativaEm) {
        this.ultimaTentativaEm = ultimaTentativaEm;
    }

    public LocalDateTime getPublicadoEm() {
        return publicadoEm;
    }

    public void setPublicadoEm(LocalDateTime publicadoEm) {
        this.publicadoEm = publicadoEm;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public void setMensagemErro(String mensagemErro) {
        this.mensagemErro = mensagemErro;
    }
}
