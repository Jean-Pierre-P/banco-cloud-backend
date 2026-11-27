package cl.duoc.bancocloud.kafkaadmin.controller;

import cl.duoc.bancocloud.kafkaadmin.dto.PartitionsRequest;
import cl.duoc.bancocloud.kafkaadmin.dto.TopicConfigRequest;
import cl.duoc.bancocloud.kafkaadmin.dto.TopicInfoResponse;
import cl.duoc.bancocloud.kafkaadmin.dto.TopicRequest;
import cl.duoc.bancocloud.kafkaadmin.service.KafkaTopicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/kafka-admin/topics")
public class KafkaTopicController {

    private final KafkaTopicService service;

    public KafkaTopicController(KafkaTopicService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> crear(@Valid @RequestBody TopicRequest request) {
        service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Tópico creado correctamente", "topico", request.name()));
    }

    @GetMapping
    public List<String> listar() {
        return service.listar();
    }

    @GetMapping("/{name}")
    public TopicInfoResponse describir(@PathVariable String name) {
        return service.describir(name);
    }

    @PatchMapping("/{name}/config")
    public Map<String, String> modificarConfig(@PathVariable String name,
                                               @Valid @RequestBody TopicConfigRequest request) {
        service.modificarConfig(name, request.configs());
        return Map.of("mensaje", "Configuración actualizada", "topico", name);
    }

    @PutMapping("/{name}/partitions")
    public Map<String, String> aumentarParticiones(@PathVariable String name,
                                                   @Valid @RequestBody PartitionsRequest request) {
        service.aumentarParticiones(name, request.partitions());
        return Map.of("mensaje", "Particiones actualizadas", "topico", name);
    }

    @DeleteMapping("/{name}")
    public Map<String, String> eliminar(@PathVariable String name) {
        service.eliminar(name);
        return Map.of("mensaje", "Tópico eliminado correctamente", "topico", name);
    }
}