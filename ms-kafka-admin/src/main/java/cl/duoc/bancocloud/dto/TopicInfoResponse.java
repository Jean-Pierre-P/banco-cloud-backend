package cl.duoc.bancocloud.kafkaadmin.dto;

import java.util.Map;

public record TopicInfoResponse(String name, int partitions, int replicationFactor, Map<String, String> configs) {
}