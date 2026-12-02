# CampusTech — Sprint 1: especificación y estructura

**Proyecto:** sistema web para la gestión de recursos universitarios.  
**Asignatura:** Programación en Java · UTS.  
**Equipo (según plan entregado):** Juan Esteban Lache García (Scrum Master) y Edwing Stiven Mejía Saenz (Developer).  
**Product Owner propuesto:** docente Barney.  
**Estado de la especificación:** propuesta de trabajo, **sujeta a la revisión y aprobación del docente**.

## 1. Constitución y visión

CampusTech centraliza la consulta, reserva, préstamo y devolución de recursos académicos para una institución y una sede. Evita reservas aprobadas superpuestas, asigna responsables a las operaciones y conserva el historial de recursos, reservas y préstamos. Los datos de demostración son ficticios.

**Product Goal:** «Centralizar la gestión de los recursos universitarios para que cada reserva, préstamo y devolución sea consultable, esté asociado a un responsable y respete la disponibilidad y las reglas de la institución».

**En alcance:** autenticación, roles, categorías, recursos tipo EQUIPO/ESPACIO, disponibilidad, solicitudes, aprobación/rechazo, préstamo físico de equipos, devoluciones, QR, reportes y registro de operaciones.  
**Fuera de alcance:** múltiples instituciones/sedes, sistema financiero, pagos, reconocimiento facial, microservicios y aplicaciones móviles nativas.

## 2. Roles y permisos

| Rol | Funciones |
|---|---|
| Administrador | Alta, edición, rol y estado de cuentas; categorías; recursos; asignación de encargado; auditoría. |
| Estudiante | Catálogo; disponibilidad; reservas propias; consulta y cancelación según reglas; QR de reservas aprobadas propias. |
| Docente | Consulta de espacios y equipos, solicitudes académicas, seguimiento/cancelación de reservas propias, QR. |
| Encargado de laboratorio | Consulta solo los recursos asignados; revisa solicitudes; registra entrega y devolución, novedades y estados operativos; valida QR. |
| Coordinador académico | Indicadores, informes, exportaciones y lectura de registros de operaciones; solicitudes excepcionales pendientes de definición del PO. |

Un usuario tiene **un rol principal**. Las acciones se protegen tanto en el menú como en la ruta del backend.

## 3. Metodología y entregables del Sprint 1

El plan utiliza Scrum (Product Backlog, Sprint Backlog, revisiones, retrospectiva) y SDD: constitución → especificación → criterios de aceptación → diseño → tareas → implementación → validación → evolución. **Las especificaciones no se consideran aprobadas automáticamente por redactarlas.**

**Sprint 1**: constitución; cinco actores y permisos; historias de usuario, requisitos y reglas; restricciones; modelo de entidades-relaciones y relaciones principales. Se entrega el presente documento y los archivos complementarios.

## 4. Requisitos funcionales (RF-01 a RF-30)

- **RF-01–04**: autenticación con cuenta activa; logout y control por rol; usuarios con correo único; asignación/activación/desactivación preservando historial.
- **RF-05–08**: categorías; catálogo de recursos con código único y baja lógica; responsables de recursos; búsqueda por nombre, categoría y estado.
- **RF-09–14**: consultar disponibilidad; solicitar reservas; consultar propias; cancelar según condiciones; recursos asignados; aprobación/rechazo por encargado autorizado.
- **RF-15–19**: entregar equipo, devolver sin duplicados, registrar novedades, bloqueo por mantenimiento e identificación por QR aleatorio sin datos sensibles.
- **RF-20–24**: indicadores, informes filtrados, exportación Excel, solicitud excepcional condicionada a definiciones del PO y auditoría de operaciones.
- **RF-25–30**: evitar superposición de reservas aprobadas, impedir más de un préstamo activo por equipo, validar formularios, interfaz adaptable por rol, consultar responsables autorizados y conservar relaciones históricas.

## 5. Requisitos no funcionales

| ID | Condición verificable |
|---|---|
| RNF-01 | Hash seguro de credenciales, sesiones y control de permisos por servidor. |
| RNF-02 | Datos ficticios y privacidad de QR y exportaciones. |
| RNF-03 | Códigos únicos, validaciones y claves foráneas. |
| RNF-04 | Aprobación de reservas con protección ante acciones simultáneas. |
| RNF-05 | Formularios claros, feedback, diseño responsive azul/blanco. |
| RNF-06 | Compatibilidad con navegadores actuales. |
| RNF-07 | Monolito MVC, controladores, entidades, repositorios y configuración; sin service. |
| RNF-08 | Aplicación accesible para pruebas locales (cambio deliberado del despliegue externo original). |
| RNF-09 | Listados ágiles con 10–15 registros de muestra; métricas formales por validar. |
| RNF-10 | Pruebas para permisos, solapamientos, préstamo, QR y Excel. |
| RNF-11 | Trazabilidad entre historia, requisito, criterio y pruebas. |
| RNF-12 | Respaldo de archivo local `datos/campustech.mv.db` antes de operaciones críticas. |

## 6. Reglas de negocio (RN-01 a RN-20)

1. Una institución y una sede (RN-01).
2. Solo usuarios activos pueden acceder; un rol principal (RN-02–03).
3. Recursos con código único, categoría, tipo y estado (RN-04).
4. Intervalo futuro válido; inicio anterior a fin; toda solicitud comienza PENDIENTE (RN-05–06).
5. Las solicitudes pendientes **no reservan** el horario; solo las APROBADAS lo bloquean (RN-07–09).
6. Solo encargado autorizado decide solicitudes ordinarias (RN-10).
7. Solo reserva APROBADA y vigente permite entrega; un EQUIPO admite un préstamo activo a la vez; los ESPACIOS no se entregan físicamente (RN-11–13).
8. Solo el encargado registra entrega/devolución y novedades (RN-14).
9. Cancelación de la propia reserva antes del inicio y sin préstamo (RN-15).
10. Recursos INACTIVOS o EN_MANTENIMIENTO no admiten aprobaciones nuevas (RN-16).
11. QR es token aleatorio; el QR **no otorga** privilegios ni contiene datos privados (RN-17).
12. Registrar autor, fecha y acción para trazabilidad (RN-18).
13. Solicitudes excepcionales requieren definición previa del PO (RN-19).
14. Interfaz en horario local de Colombia; detalles técnicos de almacenamiento revisables (RN-20).

## 7. Ejemplos de criterios de aceptación Given / When / Then

**HU-01 — autenticación**  
Dado un usuario activo con contraseña válida, cuando inicia sesión, entonces accede a un panel acorde a su rol.  
Dado un usuario desactivado, cuando intenta ingresar, entonces se deniega el acceso.

**HU-06 — catálogo de recursos**  
Dado un código único, cuando el administrador registra un recurso, entonces aparece en el catálogo y conserva su categoría y responsable.  
Dado un código duplicado, cuando intenta guardarse, entonces se rechaza el registro.

**HU-09 — disponibilidad**  
Dado un recurso con reserva APROBADA de 9:00 a 10:00, cuando se consulta de 9:30 a 10:30, entonces indica conflicto.  
Dado un periodo sin reservas aprobadas, cuando se consulta, entonces indica disponibilidad si el recurso está activo.

**HU-10 — nueva reserva**  
Dado un estudiante autenticado, cuando envía recurso, fechas futuras válidas y motivo, entonces crea una reserva PENDIENTE asociada a él.

**HU-17 — decisión de reserva**  
Dado un encargado asignado y una solicitud pendiente, cuando aprueba y no existe solapamiento, entonces la reserva pasa a APROBADA y se genera token QR.  
Cuando existe otra APROBADA en el mismo intervalo, entonces la segunda aprobación se rechaza.

**HU-19 — devolución**  
Dado un préstamo EN_CURSO, cuando el encargado recibe el equipo, entonces se registra fecha y estado DEVUELTO.  
Cuando intenta devolver de nuevo, entonces se rechaza.

**HU-22 — QR**  
Dado un token válido para reserva aprobada, cuando el encargado autorizado abre la ruta de validación, entonces ve el recurso y la reserva.  
Si no está autorizado o el token no existe, entonces no puede validar el código.

## 8. Entidades, relaciones y restricciones

El modelo está en `MODELO_DE_DATOS.md`: **Usuario, Categoria, Recurso, Reserva, Prestamo, Novedad y RegistroActividad**. Se respetan claves foráneas, historial y conservación de datos.

**Restricción original del documento:** PostgreSQL en línea y despliegue en Render.  
**Adaptación solicitada para esta entrega:** H2 de archivo local y ningún despliegue externo. Es una **modificación del plan técnico**, pendiente de ser informada/aceptada por el docente si su rúbrica exige PostgreSQL en línea. Las otras restricciones se mantienen: Java 21, Spring Boot, JPA, Thymeleaf, sin API REST, sin microservicios, sin `service`.

## 9. Revisión pendiente

Este paquete contiene una implementación y un plan de pruebas, pero no acredita por sí solo **aprobación del Product Owner**, resultados JUnit ni ejecución exitosa en STS. El equipo debe comprobarlos y registrar las evidencias reales.
