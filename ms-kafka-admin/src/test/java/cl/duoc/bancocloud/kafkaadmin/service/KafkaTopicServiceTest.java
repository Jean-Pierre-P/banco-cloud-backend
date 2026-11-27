package cl.duoc.bancocloud.kafkaadmin.service;

import cl.duoc.bancocloud.kafkaadmin.dto.TopicRequest;
import cl.duoc.bancocloud.kafkaadmin.exception.RecursoNoEncontradoException;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.DeleteTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.errors.UnknownTopicOrPartitionException;
import org.apache.kafka.common.internals.KafkaFutureImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaTopicServiceTest {

    @Mock
    Admin admin;

    @Mock
    CreateTopicsResult createResult;

    @Mock
    DeleteTopicsResult deleteResult;

    @Captor
    ArgumentCaptor<Collection<NewTopic>> captor;

    @InjectMocks
    KafkaTopicService service;

    @Test
    void crear_valido_creaElTopicoConSusParametros() {
        when(admin.createTopics(anyCollection())).thenReturn(createResult);
        when(createResult.all()).thenReturn(KafkaFuture.completedFuture(null));

        service.crear(new TopicRequest("prueba", 2, (short) 2, Map.of("retention.ms", "86400000")));

        verify(admin).createTopics(captor.capture());
        NewTopic creado = captor.getValue().iterator().next();
        assertEquals("prueba", creado.name());
        assertEquals(2, creado.numPartitions());
        assertEquals("86400000", creado.configs().get("retention.ms"));
    }

    @Test
    void eliminar_inexistente_lanzaNoEncontrado() {
        KafkaFutureImpl<Void> fallo = new KafkaFutureImpl<>();
        fallo.completeExceptionally(new UnknownTopicOrPartitionException("no existe"));
        when(admin.deleteTopics(anyCollection())).thenReturn(deleteResult);
        when(deleteResult.all()).thenReturn(fallo);

        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar("no.existe"));
    }
}