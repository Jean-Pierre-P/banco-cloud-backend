package cl.duoc.bancocloud.notificaciones.consumer.kafka;

import cl.duoc.bancocloud.notificaciones.event.MetricaClienteEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor del segundo tópico ("cheques.metricas") con su propio consumer group.
 * Sobrescribe spring.json.value.default.type porque el default global del servicio es ChequeEvent.
 */
@Component
public class MetricaKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(MetricaKafkaConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topics.metricas}",
            groupId = "metricas-notificaciones-group",
            properties = "spring.json.value.default.type=cl.duoc.bancocloud.notificaciones.event.MetricaClienteEvent"
    )
    public void onMetrica(ConsumerRecord<String, MetricaClienteEvent> record) {
        MetricaClienteEvent m = record.value();
        if (m == null) {
            log.error("METRICA Kafka inválida/no deserializable [partición {} offset {} clave={}]",
                    record.partition(), record.offset(), record.key());
            return;
        }
        log.info("METRICA Kafka [partición {} offset {}] cliente={} emitidos={} devueltos={} montoTotal={}",
                record.partition(), record.offset(), m.clienteId(),
                m.chequesEmitidos(), m.chequesDevueltos(), m.montoTotalEmitido());
    }
}