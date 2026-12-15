package cl.duoc.vidasalud.audit.repository;

import cl.duoc.vidasalud.audit.model.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AuditoriaRepository
        extends JpaRepository<RegistroAuditoria, String>, JpaSpecificationExecutor<RegistroAuditoria> {

    List<RegistroAuditoria> findByAtencionIdOrderByOcurridoEnAsc(Long atencionId);
}
