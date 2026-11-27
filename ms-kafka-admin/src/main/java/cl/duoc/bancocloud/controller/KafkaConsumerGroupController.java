package cl.duoc.bancocloud.kafkaadmin.controller;

import cl.duoc.bancocloud.kafkaadmin.dto.ConsumerGroupResponse;
import cl.duoc.bancocloud.kafkaadmin.service.KafkaConsumerGroupService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/kafka-admin/consumer-groups")
public class KafkaConsumerGroupController {

    private final KafkaConsumerGroupService service;

    public KafkaConsumerGroupController(KafkaConsumerGroupService service) {
        this.service = service;
    }

    @GetMapping
    public List<String> listar() {
        return service.listar();
    }

    @GetMapping("/{groupId}")
    public ConsumerGroupResponse describir(@PathVariable String groupId) {
        return service.describir(groupId);
    }

    @DeleteMapping("/{groupId}")
    public Map<String, String> eliminar(@PathVariable String groupId) {
        service.eliminar(groupId);
        return Map.of("mensaje", "Consumer group eliminado correctamente", "grupo", groupId);
    }
}