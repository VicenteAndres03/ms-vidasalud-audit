package cl.duoc.vidasalud.audit.kafka;

import cl.duoc.vidasalud.audit.exception.EventoInvalidoException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.TopicConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
public class KafkaAuditoriaConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaAuditoriaConfig.class);

    @Bean
    public NewTopic topicoAuditoria(@Value("${app.kafka.topico-auditoria}") String nombre,
                                    @Value("${app.kafka.particiones}") int particiones,
                                    @Value("${app.kafka.replicas}") int replicas,
                                    @Value("${app.kafka.min-insync-replicas}") String minInsync) {
        return TopicBuilder.name(nombre)
                .partitions(particiones)
                .replicas(replicas)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG,
                        TopicConfig.CLEANUP_POLICY_COMPACT + "," + TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, minInsync)
                .build();
    }

    @Bean
    public CommonErrorHandler manejadorErroresKafka(KafkaTemplate<String, Object> plantilla,
                                                    @Value("${app.kafka.sufijo-dlt}") String sufijoDlt) {
        DeadLetterPublishingRecoverer recuperador = new DeadLetterPublishingRecoverer(plantilla,
                (registro, ex) -> {
                    log.error("Kafka -> DLT: {} partición {} offset {}. Causa: {}",
                            registro.topic(), registro.partition(), registro.offset(), ex.getMessage());
                    return new TopicPartition(registro.topic() + sufijoDlt, registro.partition());
                });

        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1000);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(5000);

        DefaultErrorHandler manejador = new DefaultErrorHandler(recuperador, backOff);
        manejador.addNotRetryableExceptions(EventoInvalidoException.class);
        return manejador;
    }
}
