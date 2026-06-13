package br.edu.pucminas.academico.dto;

public class CargaAlunosResponse {

    private int quantidadeSolicitada;
    private int quantidadeCriada;
    private String mensagem;

    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public void setQuantidadeSolicitada(int quantidadeSolicitada) {
        this.quantidadeSolicitada = quantidadeSolicitada;
    }

    public int getQuantidadeCriada() {
        return quantidadeCriada;
    }

    public void setQuantidadeCriada(int quantidadeCriada) {
        this.quantidadeCriada = quantidadeCriada;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
