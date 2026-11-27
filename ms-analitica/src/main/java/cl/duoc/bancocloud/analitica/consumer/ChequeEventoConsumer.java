package cl.duoc.bancocloud.analitica.consumer;

import cl.duoc.bancocloud.analitica.dto.ChequeEventoDTO;
import cl.duoc.bancocloud.analitica.service.AnaliticaService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor Kafka del grupo "analitica-group". Solo recibe y delega en el servicio:
 * la lógica de negocio queda separada de la infraestructura de mensajería.
 * Si el servicio lanza excepción, el DefaultErrorHandler (KafkaErrorConfig) reintenta o manda a la DLT.
 */
@Component
public class ChequeEventoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ChequeEventoConsumer.class);

    private final AnaliticaService analiticaService;

    public ChequeEventoConsumer(AnaliticaService analiticaService) {
        this.analiticaService = analiticaService;
    }

    @KafkaListener(topics = "${app.kafka.topics.eventos}", groupId = "${spring.kafka.consumer.group-id}")
    public void onEvento(ConsumerRecord<String, ChequeEventoDTO> record) {
        log.info("Evento recibido topic={} partición={} offset={} clave={}",
                record.topic(), record.partition(), record.offset(), record.key());
        analiticaService.procesar(record.value());
    }
}