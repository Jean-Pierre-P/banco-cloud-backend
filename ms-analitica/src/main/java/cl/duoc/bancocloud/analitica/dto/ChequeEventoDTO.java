package cl.duoc.bancocloud.analitica.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Copia PROPIA del contrato del mensaje de "cheques.eventos" (no se comparte código con ms-cheques).
 * tipoEvento: EMITIDO | ESTADO_CAMBIADO | DEVUELTO
 */
public record ChequeEventoDTO(Long chequeId, String clienteId, String beneficiario, BigDecimal monto,
                              LocalDate fecha, String estado, String motivo, String tipoEvento) {
}