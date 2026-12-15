package cl.duoc.vidasalud.audit.kafka;

import java.time.LocalDateTime;

public record AtencionEventoDTO(
        String eventoId,
        Long atencionId,
        String pacienteId,
        String prestacion,
        Long boxId,
        String estado,
        LocalDateTime fechaAtencion,
        LocalDateTime ocurridoEn,
        String realizadoPor
) {}
