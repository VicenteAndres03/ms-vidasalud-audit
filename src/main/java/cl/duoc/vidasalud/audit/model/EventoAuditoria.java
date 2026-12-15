package cl.duoc.vidasalud.audit.model;

import java.time.LocalDateTime;

public record EventoAuditoria(
        String eventoId,
        Long atencionId,
        String pacienteId,
        String prestacion,
        Long boxId,
        String accion,
        LocalDateTime ocurridoEn,
        String origen,
        int particion,
        long offset,
        String realizadoPor
) {}
