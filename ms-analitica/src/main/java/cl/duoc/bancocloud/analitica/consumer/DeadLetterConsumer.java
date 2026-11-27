package cl.duoc.bancocloud.analitica.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Escucha la DLT (equivalente Kafka de la DLQ de RabbitMQ) y REGISTRA en logs cada mensaje no procesable.
 * Lee el valor como String para no volver a fallar con mensajes mal formados.
 */
@Component
public class DeadLetterConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeadLetterConsumer.class);

    @KafkaListener(topics = "${app.kafka.topics.eventos}.DLT", groupId = "dlt-logger-group",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void registrarMensajeMuerto(ConsumerRecord<String, String> record) {
        log.error("MENSAJE EN DLT [{}] partición={} offset={} clave={} cuerpo={} causa={}",
                record.topic(), record.partition(), record.offset(), record.key(), record.value(),
                header(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE));
    }

    private String header(ConsumerRecord<?, ?> record, String name) {
        Header h = record.headers().lastHeader(name);
        return h == null ? "n/a" : new String(h.value(), StandardCharsets.UTF_8);
    }
}