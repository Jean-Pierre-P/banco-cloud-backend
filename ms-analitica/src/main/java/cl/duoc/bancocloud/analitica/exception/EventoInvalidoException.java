package cl.duoc.bancocloud.analitica.exception;

/** Evento mal formado o con datos inválidos: no tiene sentido reintentarlo, va directo a la DLT. */
public class EventoInvalidoException extends RuntimeException {
    public EventoInvalidoException(String message) {
        super(message);
    }
}