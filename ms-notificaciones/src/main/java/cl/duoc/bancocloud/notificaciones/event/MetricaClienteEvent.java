package cl.duoc.bancocloud.notificaciones.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Copia propia del contrato publicado por ms-analitica en "cheques.metricas".
 */
public record MetricaClienteEvent(
        String clienteId,
        long chequesEmitidos,
        long chequesDevueltos,
        BigDecimal montoTotalEmitido,
        Instant actualizadoEn) {
}