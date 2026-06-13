package br.edu.pucminas.academico.dto;

public class EventoStatusResponse {

    private long totalEventosAuditados;
    private long totalSucesso;
    private long totalFalha;
    private long totalDlq;
    private Double tempoMedioProcessamentoMs;
    private Long menorTempoProcessamentoMs;
    private Long maiorTempoProcessamentoMs;
    private long totalTentativasRegistradas;
    private long totalRetriesRegistrados;
    private long totalOutbox;
    private long outboxPendentes;
    private long outboxPublicados;
    private long outboxFalhasTemporarias;
    private long outboxFalhasDefinitivas;
    private long outboxBacklog;
    private Double percentualOutboxPublicado;
    private String observacaoDisponibilidade;
    private boolean consumerAtivo;
    private String listenerId;

    public long getTotalEventosAuditados() {
        return totalEventosAuditados;
    }

    public void setTotalEventosAuditados(long totalEventosAuditados) {
        this.totalEventosAuditados = totalEventosAuditados;
    }

    public long getTotalSucesso() {
        return totalSucesso;
    }

    public void setTotalSucesso(long totalSucesso) {
        this.totalSucesso = totalSucesso;
    }

    public long getTotalFalha() {
        return totalFalha;
    }

    public void setTotalFalha(long totalFalha) {
        this.totalFalha = totalFalha;
    }

    public long getTotalDlq() {
        return totalDlq;
    }

    public void setTotalDlq(long totalDlq) {
        this.totalDlq = totalDlq;
    }

    public Double getTempoMedioProcessamentoMs() {
        return tempoMedioProcessamentoMs;
    }

    public void setTempoMedioProcessamentoMs(Double tempoMedioProcessamentoMs) {
        this.tempoMedioProcessamentoMs = tempoMedioProcessamentoMs;
    }

    public Long getMenorTempoProcessamentoMs() {
        return menorTempoProcessamentoMs;
    }

    public void setMenorTempoProcessamentoMs(Long menorTempoProcessamentoMs) {
        this.menorTempoProcessamentoMs = menorTempoProcessamentoMs;
    }

    public Long getMaiorTempoProcessamentoMs() {
        return maiorTempoProcessamentoMs;
    }

    public void setMaiorTempoProcessamentoMs(Long maiorTempoProcessamentoMs) {
        this.maiorTempoProcessamentoMs = maiorTempoProcessamentoMs;
    }

    public long getTotalTentativasRegistradas() {
        return totalTentativasRegistradas;
    }

    public void setTotalTentativasRegistradas(long totalTentativasRegistradas) {
        this.totalTentativasRegistradas = totalTentativasRegistradas;
    }

    public long getTotalRetriesRegistrados() {
        return totalRetriesRegistrados;
    }

    public void setTotalRetriesRegistrados(long totalRetriesRegistrados) {
        this.totalRetriesRegistrados = totalRetriesRegistrados;
    }

    public long getTotalOutbox() {
        return totalOutbox;
    }

    public void setTotalOutbox(long totalOutbox) {
        this.totalOutbox = totalOutbox;
    }

    public long getOutboxPendentes() {
        return outboxPendentes;
    }

    public void setOutboxPendentes(long outboxPendentes) {
        this.outboxPendentes = outboxPendentes;
    }

    public long getOutboxPublicados() {
        return outboxPublicados;
    }

    public void setOutboxPublicados(long outboxPublicados) {
        this.outboxPublicados = outboxPublicados;
    }

    public long getOutboxFalhasTemporarias() {
        return outboxFalhasTemporarias;
    }

    public void setOutboxFalhasTemporarias(long outboxFalhasTemporarias) {
        this.outboxFalhasTemporarias = outboxFalhasTemporarias;
    }

    public long getOutboxFalhasDefinitivas() {
        return outboxFalhasDefinitivas;
    }

    public void setOutboxFalhasDefinitivas(long outboxFalhasDefinitivas) {
        this.outboxFalhasDefinitivas = outboxFalhasDefinitivas;
    }

    public long getOutboxBacklog() {
        return outboxBacklog;
    }

    public void setOutboxBacklog(long outboxBacklog) {
        this.outboxBacklog = outboxBacklog;
    }

    public Double getPercentualOutboxPublicado() {
        return percentualOutboxPublicado;
    }

    public void setPercentualOutboxPublicado(Double percentualOutboxPublicado) {
        this.percentualOutboxPublicado = percentualOutboxPublicado;
    }

    public String getObservacaoDisponibilidade() {
        return observacaoDisponibilidade;
    }

    public void setObservacaoDisponibilidade(String observacaoDisponibilidade) {
        this.observacaoDisponibilidade = observacaoDisponibilidade;
    }

    public boolean isConsumerAtivo() {
        return consumerAtivo;
    }

    public void setConsumerAtivo(boolean consumerAtivo) {
        this.consumerAtivo = consumerAtivo;
    }

    public String getListenerId() {
        return listenerId;
    }

    public void setListenerId(String listenerId) {
        this.listenerId = listenerId;
    }
}
