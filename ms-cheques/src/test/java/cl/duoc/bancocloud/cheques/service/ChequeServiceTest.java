package cl.duoc.bancocloud.cheques.service;

import cl.duoc.bancocloud.cheques.dto.EmitirChequeRequest;
import cl.duoc.bancocloud.cheques.exception.ChequeNoEncontradoException;
import cl.duoc.bancocloud.cheques.messaging.kafka.producer.ChequeKafkaProducer;
import cl.duoc.bancocloud.cheques.messaging.producer.ChequeEventProducer;
import cl.duoc.bancocloud.cheques.model.Cheque;
import cl.duoc.bancocloud.cheques.model.EstadoCheque;
import cl.duoc.bancocloud.cheques.repository.ChequeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeServiceTest {

    @Mock
    ChequeRepository repository;

    @Mock
    ChequeEventProducer producer;

    @Mock
    ChequeKafkaProducer kafkaProducer;

    @InjectMocks
    ChequeService service;

    private Cheque cheque(Long id, EstadoCheque estado) {
        Cheque c = new Cheque();
        c.setId(id);
        c.setClienteId("cliente-1");
        c.setBeneficiario("Juan Pérez");
        c.setMonto(new BigDecimal("1000"));
        c.setFecha(LocalDate.now());
        c.setEstado(estado);
        return c;
    }

    @Test
    void emitir_guardaElCheque_yPublicaEnRabbitYKafka() {
        when(repository.save(any(Cheque.class))).thenAnswer(inv -> inv.getArgument(0));

        Cheque c = service.emitir("cliente-1",
                new EmitirChequeRequest("Juan Pérez", new BigDecimal("1000"), LocalDate.now()));

        assertEquals(EstadoCheque.EMITIDO, c.getEstado());
        assertEquals("cliente-1", c.getClienteId());
        verify(producer).publicarEmitido(c);
        verify(kafkaProducer).publicar(c, "EMITIDO");
    }

    @Test
    void consultarPropios_devuelveLosChequesDelCliente() {
        Cheque c = cheque(1L, EstadoCheque.EMITIDO);
        when(repository.findByClienteId("cliente-1")).thenReturn(List.of(c));

        List<Cheque> resultado = service.consultarPropios("cliente-1");

        assertEquals(1, resultado.size());
        assertEquals("cliente-1", resultado.get(0).getClienteId());
    }

    @Test
    void cambiarEstado_aDevuelto_lanzaIllegalArgument_ySinTocarNada() {
        assertThrows(IllegalArgumentException.class,
                () -> service.cambiarEstado(1L, EstadoCheque.DEVUELTO));

        verifyNoInteractions(repository, producer, kafkaProducer);
    }

    @Test
    void cambiarEstado_chequeInexistente_lanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ChequeNoEncontradoException.class,
                () -> service.cambiarEstado(99L, EstadoCheque.COBRADO));
    }

    @Test
    void registrarDevolucion_chequeEmitido_cambiaEstadoGuardaMotivoYPublica() {
        Cheque c = cheque(1L, EstadoCheque.EMITIDO);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.save(any(Cheque.class))).thenAnswer(inv -> inv.getArgument(0));

        Cheque resultado = service.registrarDevolucion(1L, "Fondos insuficientes");

        assertEquals(EstadoCheque.DEVUELTO, resultado.getEstado());
        assertEquals("Fondos insuficientes", resultado.getMotivoDevolucion());
        verify(producer).publicarDevuelto(resultado);
        verify(kafkaProducer).publicar(resultado, "DEVUELTO");
    }

    @Test
    void registrarDevolucion_chequeAnulado_lanzaIllegalState_yNoGuarda() {
        Cheque c = cheque(2L, EstadoCheque.ANULADO);
        when(repository.findById(2L)).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> service.registrarDevolucion(2L, "Motivo"));

        verify(repository, never()).save(any(Cheque.class));
    }
}