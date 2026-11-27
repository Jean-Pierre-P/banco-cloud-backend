package cl.duoc.bancocloud.analitica.service;

import cl.duoc.bancocloud.analitica.dto.ChequeEventoDTO;
import cl.duoc.bancocloud.analitica.dto.MetricaClienteDTO;
import cl.duoc.bancocloud.analitica.exception.EventoInvalidoException;
import cl.duoc.bancocloud.analitica.producer.MetricaProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AnaliticaServiceTest {

    @Mock
    MetricaProducer producer;

    @InjectMocks
    AnaliticaService service;

    private ChequeEventoDTO evento(String cliente, String monto, String tipo) {
        return new ChequeEventoDTO(1L, cliente, "Benef", new BigDecimal(monto), LocalDate.now(), "EMITIDO", null, tipo);
    }

    @Test
    void montoNegativo_lanzaEventoInvalido_yNoPublica() {
        assertThrows(EventoInvalidoException.class, () -> service.procesar(evento("c1", "-5", "EMITIDO")));
        verifyNoInteractions(producer);
    }

    @Test
    void emitidos_acumulaPorCliente_yPublicaMetrica() {
        service.procesar(evento("c1", "1000", "EMITIDO"));
        MetricaClienteDTO m = service.procesar(evento("c1", "500", "EMITIDO"));
        assertEquals(2, m.chequesEmitidos());
        assertEquals(0, new BigDecimal("1500").compareTo(m.montoTotalEmitido()));
        verify(producer, org.mockito.Mockito.times(2)).publicar(any(MetricaClienteDTO.class));
    }
}