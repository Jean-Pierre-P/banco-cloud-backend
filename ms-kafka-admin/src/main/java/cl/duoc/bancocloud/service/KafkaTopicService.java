package cl.duoc.bancocloud.kafkaadmin.service;

import cl.duoc.bancocloud.kafkaadmin.dto.TopicInfoResponse;
import cl.duoc.bancocloud.kafkaadmin.dto.TopicRequest;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.config.ConfigResource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import static cl.duoc.bancocloud.kafkaadmin.service.KafkaFutures.esperar;

/** Crear, listar, describir, modificar configuración, ampliar particiones y eliminar tópicos. */
@Service
public class KafkaTopicService {

    private final Admin admin;

    public KafkaTopicService(Admin admin) {
        this.admin = admin;
    }

    public void crear(TopicRequest r) {
        NewTopic topic = new NewTopic(r.name(), r.partitions(), r.replicationFactor());
        if (r.configs() != null && !r.configs().isEmpty()) {
            topic.configs(r.configs());
        }
        esperar(admin.createTopics(List.of(topic)).all(), "tópico " + r.name());
    }

    public List<String> listar() {
        return List.copyOf(new TreeSet<>(esperar(admin.listTopics().names(), "lista de tópicos")));
    }

    public TopicInfoResponse describir(String nombre) {
        TopicDescription desc = esperar(admin.describeTopics(List.of(nombre)).allTopicNames(), "tópico " + nombre)
                .get(nombre);
        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombre);
        Config config = esperar(admin.describeConfigs(List.of(recurso)).all(), "tópico " + nombre).get(recurso);

        Map<String, String> configs = new TreeMap<>();
        for (ConfigEntry e : config.entries()) {
            configs.put(e.name(), e.value());
        }
        int replicas = desc.partitions().isEmpty() ? 0 : desc.partitions().get(0).replicas().size();
        return new TopicInfoResponse(desc.name(), desc.partitions().size(), replicas, configs);
    }

    public void modificarConfig(String nombre, Map<String, String> cambios) {
        describir(nombre); // lanza 404 si el tópico no existe
        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombre);
        Collection<AlterConfigOp> operaciones = cambios.entrySet().stream()
                .map(e -> new AlterConfigOp(new ConfigEntry(e.getKey(), e.getValue()), AlterConfigOp.OpType.SET))
                .toList();
        Map<ConfigResource, Collection<AlterConfigOp>> request = Map.of(recurso, operaciones);
        esperar(admin.incrementalAlterConfigs(request).all(), "tópico " + nombre);
    }

    public void aumentarParticiones(String nombre, int total) {
        esperar(admin.createPartitions(Map.of(nombre, NewPartitions.increaseTo(total))).all(), "tópico " + nombre);
    }

    public void eliminar(String nombre) {
        esperar(admin.deleteTopics(List.of(nombre)).all(), "tópico " + nombre);
    }
}