package br.edu.pucminas.academico.dto;

public class DiagnosticoResponse {

    private String api;
    private String database;
    private String rabbitmq;
    private boolean consumerAtivo;
    private long outboxBacklog;
    private long outboxFalhasTemporarias;
    private String filaPrincipal;
    private String observacao;

    public String getApi() {
        return api;
    }

    public void setApi(String api) {
        this.api = api;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getRabbitmq() {
        return rabbitmq;
    }

    public void setRabbitmq(String rabbitmq) {
        this.rabbitmq = rabbitmq;
    }

    public boolean isConsumerAtivo() {
        return consumerAtivo;
    }

    public void setConsumerAtivo(boolean consumerAtivo) {
        this.consumerAtivo = consumerAtivo;
    }

    public long getOutboxBacklog() {
        return outboxBacklog;
    }

    public void setOutboxBacklog(long outboxBacklog) {
        this.outboxBacklog = outboxBacklog;
    }

    public long getOutboxFalhasTemporarias() {
        return outboxFalhasTemporarias;
    }

    public void setOutboxFalhasTemporarias(long outboxFalhasTemporarias) {
        this.outboxFalhasTemporarias = outboxFalhasTemporarias;
    }

    public String getFilaPrincipal() {
        return filaPrincipal;
    }

    public void setFilaPrincipal(String filaPrincipal) {
        this.filaPrincipal = filaPrincipal;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
