package cl.duoc.vidasalud.audit.controller;

import cl.duoc.vidasalud.audit.model.EventoAuditoria;
import cl.duoc.vidasalud.audit.service.AuditoriaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditoriaController {

    private final AuditoriaService servicio;

    public AuditoriaController(AuditoriaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/timeline/{atencionId}")
    public List<EventoAuditoria> timeline(@PathVariable Long atencionId) {
        return servicio.timelineDe(atencionId);
    }

    @GetMapping("/events")
    public List<EventoAuditoria> eventos(
            @RequestParam(required = false) String pacienteId,
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return servicio.buscar(pacienteId, usuario, accion, from, to);
    }

    @GetMapping("/stats")
    public Map<String, Integer> stats() {
        return Map.of("totalEventos", servicio.total());
    }
}
