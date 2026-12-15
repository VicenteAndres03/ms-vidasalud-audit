package cl.duoc.vidasalud.audit.service;

import cl.duoc.vidasalud.audit.model.EventoAuditoria;
import cl.duoc.vidasalud.audit.model.RegistroAuditoria;
import cl.duoc.vidasalud.audit.repository.AuditoriaRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuditoriaService {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaService.class);

    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    public boolean registrar(EventoAuditoria e) {
        if (repository.existsById(e.eventoId())) {
            log.debug("Evento {} repetido, se ignora", e.eventoId());
            return false;
        }
        repository.save(new RegistroAuditoria(e));
        log.info("AUDITORIA -> atención {} {} (paciente {}, box {}) [partición {} offset {}]",
                e.atencionId(), e.accion(), e.pacienteId(), e.boxId(), e.particion(), e.offset());
        return true;
    }

    public List<EventoAuditoria> timelineDe(Long atencionId) {
        return repository.findByAtencionIdOrderByOcurridoEnAsc(atencionId).stream()
                .map(RegistroAuditoria::aEvento)
                .toList();
    }

    public List<EventoAuditoria> buscar(String pacienteId, String usuario, String accion, LocalDateTime desde, LocalDateTime hasta) {
        Specification<RegistroAuditoria> filtro = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (pacienteId != null) {
                condiciones.add(cb.equal(root.get("pacienteId"), pacienteId));
            }
            if (usuario != null) {
                condiciones.add(cb.like(cb.lower(root.<String>get("realizadoPor")), "%" + usuario.toLowerCase() + "%"));
            }
            if (accion != null) {
                condiciones.add(cb.equal(root.get("accion"), accion.toUpperCase()));
            }
            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("ocurridoEn"), desde));
            }
            if (hasta != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.<LocalDateTime>get("ocurridoEn"), hasta));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
        return repository.findAll(filtro, Sort.by(Sort.Direction.DESC, "ocurridoEn")).stream()
                .map(RegistroAuditoria::aEvento)
                .toList();
    }

    public int total() {
        return (int) repository.count();
    }
}
