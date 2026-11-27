package cl.duoc.bancocloud.analitica.producer;

import cl.duoc.bancocloud.analitica.dto.MetricaClienteDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Productor Kafka: publica las métricas agregadas en "cheques.metricas" (tópico compactado). */
@Component
public class MetricaProducer {

    private static final Logger log = LoggerFactory.getLogger(MetricaProducer.class);

    private final KafkaTemplate<String, MetricaClienteDTO> kafkaTemplate;
    private final String topic;

    public MetricaProducer(KafkaTemplate<String, MetricaClienteDTO> kafkaTemplate,
                           @Value("${app.kafka.topics.metricas}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publicar(MetricaClienteDTO metrica) {
        kafkaTemplate.send(topic, metrica.clienteId(), metrica).whenComplete((res, ex) -> {
            if (ex != null) {
                log.error("Error publicando métrica del cliente {}: {}", metrica.clienteId(), ex.getMessage());
            } else {
                log.info("Métrica del cliente {} publicada en {} (partición {}, offset {})", metrica.clienteId(),
                        topic, res.getRecordMetadata().partition(), res.getRecordMetadata().offset());
            }
        });
    }
}