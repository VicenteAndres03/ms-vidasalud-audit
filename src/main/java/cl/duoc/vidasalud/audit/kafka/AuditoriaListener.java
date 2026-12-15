package cl.duoc.vidasalud.audit.kafka;

import cl.duoc.vidasalud.audit.exception.EventoInvalidoException;
import cl.duoc.vidasalud.audit.model.EventoAuditoria;
import cl.duoc.vidasalud.audit.service.AuditoriaService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaListener.class);

    private final AuditoriaService servicio;
    private final KafkaTemplate<String, Object> plantilla;
    private final String topicoAuditoria;

    public AuditoriaListener(AuditoriaService servicio,
                             KafkaTemplate<String, Object> plantilla,
                             @Value("${app.kafka.topico-auditoria}") String topicoAuditoria) {
        this.servicio = servicio;
        this.plantilla = plantilla;
        this.topicoAuditoria = topicoAuditoria;
    }

    @KafkaListener(
            id = "audit-timeline-listener",
            topics = "${app.kafka.topico-atenciones}",
            groupId = "${app.kafka.grupo-auditoria}",
            concurrency = "${app.kafka.concurrencia}",
            properties = "spring.json.value.default.type=cl.duoc.vidasalud.audit.kafka.AtencionEventoDTO")
    public void onEvento(ConsumerRecord<String, AtencionEventoDTO> registro) {
        log.info("Kafka [audit-timeline] recibido {} partición {} offset {} clave {}",
                registro.topic(), registro.partition(), registro.offset(), registro.key());

        AtencionEventoDTO ev = registro.value();
        validar(ev);

        EventoAuditoria auditoria = new EventoAuditoria(
                ev.eventoId(), ev.atencionId(), ev.pacienteId(), ev.prestacion(), ev.boxId(),
                ev.estado(), ev.ocurridoEn(), "ms-vidasalud-appointments",
                registro.partition(), registro.offset(), ev.realizadoPor());

        if (servicio.registrar(auditoria)) {
            plantilla.send(topicoAuditoria, String.valueOf(ev.atencionId()), auditoria);
        }
    }

    private void validar(AtencionEventoDTO e) {
        if (e == null || e.eventoId() == null || e.atencionId() == null
                || e.estado() == null || e.ocurridoEn() == null) {
            throw new EventoInvalidoException("Faltan campos obligatorios (eventoId, atencionId, estado, ocurridoEn)");
        }
    }
}
