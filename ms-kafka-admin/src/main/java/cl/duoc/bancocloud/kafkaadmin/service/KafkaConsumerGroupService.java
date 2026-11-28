package cl.duoc.bancocloud.kafkaadmin.service;

import cl.duoc.bancocloud.kafkaadmin.dto.ConsumerGroupResponse;
import cl.duoc.bancocloud.kafkaadmin.exception.RecursoNoEncontradoException;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.ConsumerGroupDescription;
import org.apache.kafka.clients.admin.ConsumerGroupListing;
import org.apache.kafka.clients.admin.ListOffsetsResult.ListOffsetsResultInfo;
import org.apache.kafka.clients.admin.MemberDescription;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cl.duoc.bancocloud.kafkaadmin.service.KafkaFutures.esperar;

/** Listar, inspeccionar (miembros, offsets y lag) y eliminar consumer groups. */
@Service
public class KafkaConsumerGroupService {

    private final Admin admin;

    public KafkaConsumerGroupService(Admin admin) {
        this.admin = admin;
    }

    public List<String> listar() {
        return esperar(admin.listConsumerGroups().all(), "lista de consumer groups").stream()
                .map(ConsumerGroupListing::groupId)
                .sorted()
                .toList();
    }

    public ConsumerGroupResponse describir(String groupId) {
        ConsumerGroupDescription desc = esperar(admin.describeConsumerGroups(List.of(groupId)).all(),
                "grupo " + groupId).get(groupId);

        Map<TopicPartition, OffsetAndMetadata> confirmados = esperar(
                admin.listConsumerGroupOffsets(groupId).partitionsToOffsetAndMetadata(), "grupo " + groupId);

        if (desc.members().isEmpty() && confirmados.isEmpty()) {
            throw new RecursoNoEncontradoException("No existe: grupo " + groupId);
        }

        Map<TopicPartition, OffsetSpec> consulta = new HashMap<>();
        confirmados.keySet().forEach(tp -> consulta.put(tp, OffsetSpec.latest()));
        Map<TopicPartition, ListOffsetsResultInfo> finales = consulta.isEmpty()
                ? Map.of() : esperar(admin.listOffsets(consulta).all(), "offsets del grupo " + groupId);

        List<ConsumerGroupResponse.OffsetParticion> offsets = new ArrayList<>();
        long lagTotal = 0;
        for (Map.Entry<TopicPartition, OffsetAndMetadata> e : confirmados.entrySet()) {
            long confirmado = e.getValue().offset();
            long fin = finales.get(e.getKey()).offset();
            long lag = Math.max(0, fin - confirmado);
            lagTotal += lag;
            offsets.add(new ConsumerGroupResponse.OffsetParticion(
                    e.getKey().topic(), e.getKey().partition(), confirmado, fin, lag));
        }
        offsets.sort(Comparator.comparing(ConsumerGroupResponse.OffsetParticion::topico)
                .thenComparingInt(ConsumerGroupResponse.OffsetParticion::particion));

        List<ConsumerGroupResponse.Miembro> miembros = new ArrayList<>();
        for (MemberDescription m : desc.members()) {
            List<String> particiones = m.assignment().topicPartitions().stream()
                    .map(TopicPartition::toString).sorted().toList();
            miembros.add(new ConsumerGroupResponse.Miembro(m.clientId(), m.host(), particiones));
        }
        return new ConsumerGroupResponse(groupId, desc.partitionAssignor(), miembros, offsets, lagTotal);
    }

    public void eliminar(String groupId) {
        esperar(admin.deleteConsumerGroups(List.of(groupId)).all(), "grupo " + groupId);
    }
}