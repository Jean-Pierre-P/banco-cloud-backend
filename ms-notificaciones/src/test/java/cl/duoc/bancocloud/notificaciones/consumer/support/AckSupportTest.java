package cl.duoc.bancocloud.notificaciones.consumer.support;

import cl.duoc.bancocloud.notificaciones.exception.MensajeNoRecuperableException;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Verifica la política de ACK / NACK que decide qué mensajes van a la DLQ. */
class AckSupportTest {

    private final Channel channel = mock(Channel.class);

    @Test
    void exito_confirmaElMensaje() throws IOException {
        AckSupport.procesar(channel, 1L, false, "prueba", () -> { });

        verify(channel).basicAck(1L, false);
        verify(channel, never()).basicNack(anyLong(), anyBoolean(), anyBoolean());
    }

    @Test
    void errorNoRecuperable_vaDirectoALaDlq() throws IOException {
        AckSupport.procesar(channel, 2L, false, "prueba", () -> {
            throw new MensajeNoRecuperableException("monto inválido");
        });

        verify(channel).basicNack(2L, false, false);
    }

    @Test
    void errorRecuperable_primerIntento_seReencola() throws IOException {
        AckSupport.procesar(channel, 3L, false, "prueba", () -> {
            throw new RuntimeException("falla temporal");
        });

        verify(channel).basicNack(3L, false, true);
    }

    @Test
    void errorRecuperable_enElReintento_vaALaDlq() throws IOException {
        AckSupport.procesar(channel, 4L, true, "prueba", () -> {
            throw new RuntimeException("sigue fallando");
        });

        verify(channel).basicNack(4L, false, false);
    }
}