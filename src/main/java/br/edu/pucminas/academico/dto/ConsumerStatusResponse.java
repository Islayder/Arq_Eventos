package br.edu.pucminas.academico.dto;

public class ConsumerStatusResponse {

    private String listenerId;
    private boolean running;
    private String mensagem;

    public ConsumerStatusResponse() {
    }

    public ConsumerStatusResponse(String listenerId, boolean running, String mensagem) {
        this.listenerId = listenerId;
        this.running = running;
        this.mensagem = mensagem;
    }

    public String getListenerId() {
        return listenerId;
    }

    public void setListenerId(String listenerId) {
        this.listenerId = listenerId;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
