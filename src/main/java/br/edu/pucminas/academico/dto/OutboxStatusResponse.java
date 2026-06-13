package br.edu.pucminas.academico.dto;

public class OutboxStatusResponse {

    private long total;
    private long pendentes;
    private long publicados;
    private long falhasTemporarias;
    private long falhasDefinitivas;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getPendentes() {
        return pendentes;
    }

    public void setPendentes(long pendentes) {
        this.pendentes = pendentes;
    }

    public long getPublicados() {
        return publicados;
    }

    public void setPublicados(long publicados) {
        this.publicados = publicados;
    }

    public long getFalhasTemporarias() {
        return falhasTemporarias;
    }

    public void setFalhasTemporarias(long falhasTemporarias) {
        this.falhasTemporarias = falhasTemporarias;
    }

    public long getFalhasDefinitivas() {
        return falhasDefinitivas;
    }

    public void setFalhasDefinitivas(long falhasDefinitivas) {
        this.falhasDefinitivas = falhasDefinitivas;
    }
}
