package cl.duoc.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

/** Modificación de configuraciones de un tópico, por ejemplo {"retention.ms": "86400000"}. */
public record TopicConfigRequest(
        @NotEmpty(message = "Debe indicar al menos una configuración") Map<String, String> configs) {
}