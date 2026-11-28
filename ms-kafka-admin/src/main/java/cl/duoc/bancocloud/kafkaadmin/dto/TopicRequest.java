package cl.duoc.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

/** Creación de un tópico. configs es opcional: retention.ms, cleanup.policy, min.insync.replicas, etc. */
public record TopicRequest(
        @NotBlank(message = "El nombre del tópico es obligatorio") String name,
        @Min(value = 1, message = "Debe tener al menos 1 partición") int partitions,
        @Min(value = 1, message = "El factor de replicación debe ser al menos 1") short replicationFactor,
        Map<String, String> configs) {
}