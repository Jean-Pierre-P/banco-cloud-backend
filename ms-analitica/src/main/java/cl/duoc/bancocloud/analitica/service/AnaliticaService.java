package cl.duoc.bancocloud.analitica.service;

import cl.duoc.bancocloud.analitica.dto.ChequeEventoDTO;
import cl.duoc.bancocloud.analitica.dto.MetricaClienteDTO;
import cl.duoc.bancocloud.analitica.exception.EventoInvalidoException;
import cl.duoc.bancocloud.analitica.producer.MetricaProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lógica de negocio de la analítica. No sabe nada de @KafkaListener: solo recibe el DTO.
 * Como la clave de los mensajes es clienteId, todos los eventos de un cliente llegan a la misma
 * partición (y por tanto a la misma instancia del grupo), así el acumulado en memoria es consistente.
 */
@Service
public class AnaliticaService {

    private static final Logger log = LoggerFactory.getLogger(AnaliticaService.class);

    private final Map<String, MetricaClienteDTO> acumulado = new ConcurrentHashMap<>();
    private final MetricaProducer producer;

    public AnaliticaService(MetricaProducer producer) {
        this.producer = producer;
    }

    public MetricaClienteDTO procesar(ChequeEventoDTO e) {
        validar(e);
        MetricaClienteDTO nueva = new MetricaClienteDTO(e.clienteId(),
                "EMITIDO".equals(e.tipoEvento()) ? 1 : 0,
                "DEVUELTO".equals(e.tipoEvento()) ? 1 : 0,
                "EMITIDO".equals(e.tipoEvento()) ? e.monto() : BigDecimal.ZERO,
                Instant.now());

        MetricaClienteDTO total = acumulado.merge(e.clienteId(), nueva, (a, n) -> new MetricaClienteDTO(
                a.clienteId(),
                a.chequesEmitidos() + n.chequesEmitidos(),
                a.chequesDevueltos() + n.chequesDevueltos(),
                a.montoTotalEmitido().add(n.montoTotalEmitido()),
                Instant.now()));

        log.info("Métrica actualizada cliente={} emitidos={} devueltos={} montoEmitido={}",
                total.clienteId(), total.chequesEmitidos(), total.chequesDevueltos(), total.montoTotalEmitido());
        producer.publicar(total);
        return total;
    }

    private void validar(ChequeEventoDTO e) {
        if (e == null || e.chequeId() == null || e.clienteId() == null || e.clienteId().isBlank()) {
            throw new EventoInvalidoException("Evento inválido: faltan chequeId o clienteId");
        }
        if (e.tipoEvento() == null) {
            throw new EventoInvalidoException("Evento inválido: falta tipoEvento");
        }
        if (e.monto() == null || e.monto().signum() <= 0) {
            throw new EventoInvalidoException("Evento inválido: monto debe ser mayor a 0");
        }
    }
}