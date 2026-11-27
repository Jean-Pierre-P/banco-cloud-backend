package cl.duoc.bancocloud.kafkaadmin.exception;

public class RecursoYaExisteException extends RuntimeException {
    public RecursoYaExisteException(String message) {
        super(message);
    }
}