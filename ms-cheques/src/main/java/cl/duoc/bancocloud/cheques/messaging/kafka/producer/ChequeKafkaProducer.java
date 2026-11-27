package cl.duoc.bancocloud.cheques.messaging.kafka.producer;

import cl.duoc.bancocloud.cheques.messaging.kafka.event.ChequeKafkaEvent;
import cl.duoc.bancocloud.cheques.model.Cheque;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Productor Kafka. Complementa a RabbitMQ: si Kafka falla, solo se registra el error
 * y el flujo de RabbitMQ (notificaciones) y la operación de negocio no se ven afectados.
 */
@Component
public class ChequeKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(ChequeKafkaProducer.class);

    private final KafkaTemplate<String, ChequeKafkaEvent> kafkaTemplate;
    private final String topic;

    public ChequeKafkaProducer(KafkaTemplate<String, ChequeKafkaEvent> kafkaTemplate,
                               @Value("${app.kafka.topics.eventos}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publicar(Cheque c, String tipoEvento) {
        ChequeKafkaEvent evento = new ChequeKafkaEvent(c.getId(), c.getClienteId(), c.getBeneficiario(),
                c.getMonto(), c.getFecha(), c.getEstado().name(), c.getMotivoDevolucion(), tipoEvento);
        try {
            kafkaTemplate.send(topic, evento.clienteId(), evento).whenComplete((res, ex) -> {
                if (ex != null) {
                    log.error("Kafka: error publicando evento {} del cheque {}: {}",
                            tipoEvento, evento.chequeId(), ex.getMessage());
                } else {
                    log.info("Kafka: evento {} del cheque {} publicado en {} (partición {}, offset {})",
                            tipoEvento, evento.chequeId(), topic,
                            res.getRecordMetadata().partition(), res.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("Kafka no disponible, el flujo RabbitMQ continúa: {}", e.getMessage());
        }
    }
}