# ms-vidasalud-audit

Auditoría de atenciones (solo lectura). Consume Kafka y construye el timeline.

- **Consume:** `vidasalud.atenciones.eventos` (grupo `audit-timeline`, 3 hilos)
- **Produce:** `vidasalud.audit.timeline` (3 particiones, 3 réplicas, `compact,delete`, 30 días, clave = id de la atención)
- **Errores:** 3 reintentos (1s, 2s, 4s) y luego `vidasalud.atenciones.eventos.DLT`; mensajes inválidos directo al DLT
- **Idempotencia:** descarta `eventoId` repetidos
- **API** (ADMIN / AUDITOR, solo GET), puerto 8086:
  - `GET /api/audit/timeline/{atencionId}`
  - `GET /api/audit/events?pacienteId=&accion=&from=&to=`
  - `GET /api/audit/stats`
