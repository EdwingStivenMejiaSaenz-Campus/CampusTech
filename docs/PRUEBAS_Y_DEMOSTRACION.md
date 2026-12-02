# Lista de pruebas y secuencia de demostración CampusTech

**Estado:** Casos preparados para ejecutar. No se inventan capturas, pruebas exitosas ni firmas de aprobación.

## Pruebas manuales sugeridas

| Caso | Perfil | Pasos | Resultado esperado |
|---|---|---|---|
| P01 | Visitante | Abrir `http://localhost:8080/` | Landing responsive y botón de ingresar. |
| P02 | Administrador | Login y visitar Usuarios | Lista de cuentas y roles; nuevo usuario con correo único. |
| P03 | Estudiante | Intentar `/admin/usuarios` | Acceso denegado (403). |
| P04 | Administrador | Crear categoría y recurso | Recurso visible en catálogo; no admite código duplicado. |
| P05 | Estudiante | Buscar un recurso y consultar fechas | Informa disponibilidad conforme a reservas APROBADAS. |
| P06 | Estudiante | Crear una reserva futura válida | Solicitud PENDIENTE asociada al estudiante. |
| P07 | Encargado | Aprobar primera reserva, intentar aprobar otra que se solape | Primera APROBADA; segunda rechazada por conflicto. |
| P08 | Estudiante | Ver QR de reserva propia aprobada | Imagen PNG QR sin datos personales incrustados. |
| P09 | Encargado | Validar QR | Se consulta la reserva aprobada solo si el recurso le pertenece. |
| P10 | Encargado | Entregar equipo en horario válido | Un préstamo EN_CURSO y sin duplicado. |
| P11 | Encargado | Devolver y tratar de devolver otra vez | Estado DEVUELTO y segundo intento rechazado. |
| P12 | Encargado | Poner recurso EN_MANTENIMIENTO | No permite nuevas aprobaciones. |
| P13 | Coordinador | Filtrar reportes y exportar | Archivo `.xlsx` con datos filtrados, sin contraseñas. |
| P14 | Administrador | Ver auditoría | Operaciones con usuario, fecha y acción. |
| P15 | Administrador | Desactivar cuenta y probar nuevo login | Acceso bloqueado, con historial conservado. |

## JUnit

Las pruebas de humo están en `src/test/java/com/campustech/CampusTechSmokeTest.java`. Ejecutarlas desde STS: **Run As → JUnit Test** o mediante `mvn test` desde la carpeta del proyecto. No se han ejecutado en este entorno porque Maven/dependencias no están disponibles aquí.

## Guion de exposición (Sprint 1)

1. Presentación de la landing y propósito del sistema (30 segundos).
2. Product Goal y alcance: un campus, una sede, cinco roles (40 segundos).
3. SDD + Scrum: constitución, specs, criterios, MER y plan de sprints (1 minuto).
4. Demostración de roles y sus vistas diferentes (1 minuto).
5. Estructura de las siete entidades y relaciones principales (1 minuto).
6. Como anticipo de implementación, crear una reserva, aprobarla y ver QR (2 minutos).
7. Decisiones técnicas y cierre: local H2 por indicación del usuario; informar si profesor exige PostgreSQL y despliegue en línea (30 segundos).

**Nota importante:** El documento base sitúa las funcionalidades operativas en sprints 2–4. Si el docente evalúa exclusivamente Sprint 1, dar prioridad a especificación, roles, historias, reglas, restricciones y MER, sin presentar funciones extra como requisitos de ese sprint.
