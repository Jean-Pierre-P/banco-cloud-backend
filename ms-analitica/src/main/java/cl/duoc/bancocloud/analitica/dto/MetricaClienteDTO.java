package cl.duoc.bancocloud.analitica.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Métrica acumulada por cliente. Se publica en "cheques.metricas" con clave = clienteId. */
public record MetricaClienteDTO(String clienteId, long chequesEmitidos, long chequesDevueltos,
                                BigDecimal montoTotalEmitido, Instant actualizadoEn) {
}