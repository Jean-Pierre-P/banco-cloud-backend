package cl.duoc.bancocloud.notificaciones.service;

import cl.duoc.bancocloud.notificaciones.event.ChequeEvent;
import cl.duoc.bancocloud.notificaciones.exception.MensajeNoRecuperableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificacionServiceTest {

    private final NotificacionService service = new NotificacionService();

    private ChequeEvent evento(Long id, String cliente, String monto) {
        return new ChequeEvent(id, cliente, "Juan Pérez", monto == null ? null : new BigDecimal(monto),
                LocalDate.now(), "EMITIDO", null, "EMITIDO");
    }

    @Test
    void notificarEmision_eventoValido_noLanzaExcepcion() {
        assertDoesNotThrow(() -> service.notificarEmision(evento(1L, "c1", "1000")));
    }

    @Test
    void notificarEmision_montoNegativo_lanzaNoRecuperable() {
        assertThrows(MensajeNoRecuperableException.class,
                () -> service.notificarEmision(evento(1L, "c1", "-5")));
    }

    @Test
    void notificarCambioEstado_sinClienteId_lanzaNoRecuperable() {
        assertThrows(MensajeNoRecuperableException.class,
                () -> service.notificarCambioEstado(evento(1L, null, "1000")));
    }

    @Test
    void notificarDevolucion_eventoNulo_lanzaNoRecuperable() {
        assertThrows(MensajeNoRecuperableException.class, () -> service.notificarDevolucion(null));
    }
}