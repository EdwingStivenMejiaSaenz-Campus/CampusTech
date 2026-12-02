# Modelo de entidades y relaciones — CampusTech

Siete entidades tal como propone el plan inicial. Los salones y laboratorios se registran como Recurso/ESPACIO; los computadores y proyectores, como Recurso/EQUIPO.

| Entidad | Campos principales | Función |
|---|---|---|
| Usuario (`UserAccount`) | id, fullName, email único, passwordHash, role, active, createdAt | Autenticación, autorizaciones y responsables. |
| Categoria (`Category`) | id, name único, description | Clasificación de recursos. |
| Recurso (`Resource`) | id, code único, name, description, type, status, location, category, manager | Inventario de equipos y espacios. |
| Reserva (`Booking`) | id, requester, resource, startAt, endAt, motive, status, createdAt, decidedBy, decidedAt, qrToken | Solicitud y decisión. |
| Prestamo (`Loan`) | id, booking único, deliveredBy, receivedBy, deliveredAt, returnedAt, status, notes | Entrega y devolución de EQUIPOS. |
| Novedad (`Incident`) | id, resource, loan opcional, registeredBy, occurredAt, type, description | Incidentes y daños. |
| RegistroActividad (`ActivityLog`) | id, actor, occurredAt, action, entityType, entityId, details | Auditoría de cambios críticos. |

```mermaid
erDiagram
  USUARIO ||--o{ RESERVA : solicita
  USUARIO ||--o{ RECURSO : administra
  CATEGORIA ||--o{ RECURSO : agrupa
  RECURSO ||--o{ RESERVA : recibe
  RESERVA ||--o| PRESTAMO : origina
  RECURSO ||--o{ NOVEDAD : registra
  PRESTAMO o|--o{ NOVEDAD : involucra
  USUARIO ||--o{ REGISTRO_ACTIVIDAD : genera
  USUARIO ||--o{ RESERVA : decide
  USUARIO ||--o{ PRESTAMO : entrega_recibe
```

## Invariantes

- No se borran físicamente recursos con historial: pasan a `INACTIVO`.
- Correo, código y categoría son únicos.
- Solo una reserva aprobada ocupa un recurso durante un intervalo determinado.
- La aprobación utiliza un bloqueo pesimista del registro del recurso en una transacción.
- Un préstamo se vincula de manera única a una reserva.
- El QR almacena solamente un token aleatorio único; los datos se consultan al validar autorización.
- Para demostraciones, el archivo H2 se crea en `datos/campustech.mv.db` y persiste entre reinicios.
