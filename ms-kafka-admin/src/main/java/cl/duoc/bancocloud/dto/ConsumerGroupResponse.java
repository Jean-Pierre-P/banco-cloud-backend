package cl.duoc.bancocloud.kafkaadmin.dto;

import java.util.List;

/** Detalle de un consumer group: miembros conectados y, por partición, offset confirmado y lag. */
public record ConsumerGroupResponse(String groupId, String partitionAssignor, List<Miembro> miembros,
                                    List<OffsetParticion> offsets, long lagTotal) {

    public record Miembro(String clientId, String host, List<String> particiones) {
    }

    public record OffsetParticion(String topico, int particion, long offsetConfirmado, long offsetFinal, long lag) {
    }
}