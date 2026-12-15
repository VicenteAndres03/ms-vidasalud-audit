package cl.duoc.vidasalud.audit.service;

import cl.duoc.vidasalud.audit.model.EventoAuditoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import(AuditoriaService.class)
class AuditoriaServiceTest {

    @Autowired
    private AuditoriaService s;

    private EventoAuditoria evento(String id, long atencion, String accion, int minuto) {
        return new EventoAuditoria(id, atencion, "p1", "Control", 1L, accion,
                LocalDateTime.of(2026, 12, 1, 10, minuto), "ms-vidasalud-appointments", 0, minuto, "recepcion@vidasalud.cl");
    }

    @Test
    void ignoraEventosRepetidos() {
        assertTrue(s.registrar(evento("a", 1, "SOLICITADA", 0)));
        assertFalse(s.registrar(evento("a", 1, "SOLICITADA", 0)));
        assertEquals(1, s.total());
    }

    @Test
    void timelineVieneOrdenadoPorFecha() {
        s.registrar(evento("b", 7, "CONFIRMADA", 5));
        s.registrar(evento("a", 7, "SOLICITADA", 1));
        s.registrar(evento("c", 8, "SOLICITADA", 2));
        var t = s.timelineDe(7L);
        assertEquals(2, t.size());
        assertEquals("SOLICITADA", t.get(0).accion());
    }

    @Test
    void filtraPorAccion() {
        s.registrar(evento("a", 1, "SOLICITADA", 0));
        s.registrar(evento("b", 1, "CERRADA", 9));
        assertEquals(1, s.buscar(null, null, "cerrada", null, null).size());
    }
}
