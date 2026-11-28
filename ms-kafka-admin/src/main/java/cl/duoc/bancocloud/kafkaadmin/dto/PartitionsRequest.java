package cl.duoc.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.Min;

/** Nuevo total de particiones (Kafka solo permite aumentar, nunca disminuir). */
public record PartitionsRequest(@Min(value = 1, message = "Debe tener al menos 1 partición") int partitions) {
}