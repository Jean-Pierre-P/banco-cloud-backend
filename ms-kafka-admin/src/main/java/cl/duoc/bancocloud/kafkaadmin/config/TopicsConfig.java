package cl.duoc.bancocloud.kafkaadmin.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Tópicos del sistema, declarados con sus parámetros de administración. KafkaAdmin los crea al arrancar
 * este servicio (si ya existen no los modifica; para eso están los endpoints de la API).
 * Requiere 3 brokers (replicationFactor = 3), como en docker-compose.kafka.yml.
 */
@Configuration
public class TopicsConfig {

    /** Flujo de eventos de cheques: se conserva 7 días, 3 particiones para repartir carga entre consumidores. */
    @Bean
    NewTopic chequesEventos() {
        return TopicBuilder.name("cheques.eventos").partitions(3).replicas(3)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .build();
    }

    /** Métricas por cliente: tópico compactado, solo interesa el último valor de cada clave (clienteId). */
    @Bean
    NewTopic chequesMetricas() {
        return TopicBuilder.name("cheques.metricas").partitions(3).replicas(3)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_COMPACT)
                .config(TopicConfig.MIN_CLEANABLE_DIRTY_RATIO_CONFIG, "0.1")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .build();
    }

    /** Dead Letter Topic: mismas particiones que el original; retención 30 días para poder investigar. */
    @Bean
    NewTopic chequesEventosDlt() {
        return TopicBuilder.name("cheques.eventos.DLT").partitions(3).replicas(3)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .build();
    }
}