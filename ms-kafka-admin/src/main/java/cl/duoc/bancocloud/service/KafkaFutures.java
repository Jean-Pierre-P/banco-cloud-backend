package cl.duoc.bancocloud.kafkaadmin.service;

import cl.duoc.bancocloud.kafkaadmin.exception.RecursoNoEncontradoException;
import cl.duoc.bancocloud.kafkaadmin.exception.RecursoYaExisteException;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.errors.GroupIdNotFoundException;
import org.apache.kafka.common.errors.GroupNotEmptyException;
import org.apache.kafka.common.errors.InvalidConfigurationException;
import org.apache.kafka.common.errors.InvalidPartitionsException;
import org.apache.kafka.common.errors.InvalidReplicationFactorException;
import org.apache.kafka.common.errors.InvalidTopicException;
import org.apache.kafka.common.errors.TopicExistsException;
import org.apache.kafka.common.errors.UnknownTopicOrPartitionException;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Espera el resultado de las operaciones del AdminClient y traduce los errores de Kafka a errores HTTP. */
final class KafkaFutures {

    private static final long TIMEOUT_SEGUNDOS = 10;

    private KafkaFutures() {
    }

    static <T> T esperar(KafkaFuture<T> future, String recurso) {
        try {
            return future.get(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KafkaException("Operación interrumpida");
        } catch (TimeoutException e) {
            throw new KafkaException("Tiempo de espera agotado al comunicarse con Kafka");
        } catch (ExecutionException e) {
            Throwable causa = e.getCause() == null ? e : e.getCause();
            if (causa instanceof UnknownTopicOrPartitionException || causa instanceof GroupIdNotFoundException) {
                throw new RecursoNoEncontradoException("No existe: " + recurso);
            }
            if (causa instanceof TopicExistsException) {
                throw new RecursoYaExisteException("Ya existe: " + recurso);
            }
            if (causa instanceof GroupNotEmptyException) {
                throw new RecursoYaExisteException("El grupo " + recurso + " tiene consumidores activos y no puede eliminarse");
            }
            if (causa instanceof InvalidTopicException || causa instanceof InvalidConfigurationException
                    || causa instanceof InvalidPartitionsException || causa instanceof InvalidReplicationFactorException) {
                throw new IllegalArgumentException(causa.getMessage());
            }
            throw new KafkaException(causa.getMessage(), causa);
        }
    }
}