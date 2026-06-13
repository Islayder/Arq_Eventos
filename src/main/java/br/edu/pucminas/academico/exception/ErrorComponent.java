package br.edu.pucminas.academico.exception;

public final class ErrorComponent {

    public static final String API = "API";
    public static final String API_VALIDATION = "API_VALIDATION";
    public static final String DATABASE = "DATABASE";
    public static final String RABBITMQ = "RABBITMQ";
    public static final String OUTBOX = "OUTBOX";
    public static final String CONSUMER = "CONSUMER";

    private ErrorComponent() {
    }
}
