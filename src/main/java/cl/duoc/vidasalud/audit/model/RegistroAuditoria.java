package cl.duoc.vidasalud.audit.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "AUDITORIA_EVENTOS")
public class RegistroAuditoria {

    @Id
    @Column(length = 64)
    private String eventoId;

    @Column(nullable = false)
    private Long atencionId;

    private String pacienteId;
    private String prestacion;
    private Long boxId;

    @Column(nullable = false, length = 20)
    private String accion;

    @Column(nullable = false)
    private LocalDateTime ocurridoEn;

    private String origen;
    private int particion;

    @Column(name = "kafka_offset")
    private long posicion;

    private String realizadoPor;

    protected RegistroAuditoria() {
    }

    public RegistroAuditoria(EventoAuditoria e) {
        this.eventoId = e.eventoId();
        this.atencionId = e.atencionId();
        this.pacienteId = e.pacienteId();
        this.prestacion = e.prestacion();
        this.boxId = e.boxId();
        this.accion = e.accion();
        this.ocurridoEn = e.ocurridoEn();
        this.origen = e.origen();
        this.particion = e.particion();
        this.posicion = e.offset();
        this.realizadoPor = e.realizadoPor();
    }

    public EventoAuditoria aEvento() {
        return new EventoAuditoria(eventoId, atencionId, pacienteId, prestacion, boxId,
                accion, ocurridoEn, origen, particion, posicion, realizadoPor);
    }
}
