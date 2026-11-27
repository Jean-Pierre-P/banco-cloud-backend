package cl.duoc.bancocloud.cheques.messaging.kafka.event;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO que se publica en el tópico Kafka "cheques.eventos".
 * tipoEvento: EMITIDO | ESTADO_CAMBIADO | DEVUELTO. La clave del mensaje es clienteId.
 */
public record ChequeKafkaEvent(Long chequeId, String clienteId, String beneficiario, BigDecimal monto,
                               LocalDate fecha, String estado, String motivo, String tipoEvento) {
}