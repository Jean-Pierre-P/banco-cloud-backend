package cl.duoc.bancocloud.notificaciones.consumer.kafka;

import cl.duoc.bancocloud.notificaciones.event.ChequeEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Segundo consumer group sobre el MISMO tópico "cheques.eventos": "auditoria-group" recibe todos los
 * eventos, independientemente de "analitica-group" (ms-analitica). Así se ve la diferencia con las colas
 * de RabbitMQ: en Kafka varios grupos leen el mismo flujo sin competir entre sí.
 * No interfiere con los @RabbitListener de las notificaciones.
 */
@Component
public class AuditoriaKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaKafkaConsumer.class);

    @KafkaListener(topics = "${app.kafka.topics.eventos}", groupId = "${spring.kafka.consumer.group-id}")
    public void auditar(ConsumerRecord<String, ChequeEvent> record) {
        ChequeEvent e = record.value();
        log.info("AUDITORIA Kafka [partición {} offset {}] cheque={} cliente={} tipo={} estado={} monto={}",
                record.partition(), record.offset(), e.chequeId(), e.clienteId(), e.tipoEvento(), e.estado(), e.monto());
    }
}