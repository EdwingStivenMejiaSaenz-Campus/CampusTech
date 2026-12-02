# Product Backlog y planificación — CampusTech

Según el documento del equipo, la solución se organiza en **cuatro sprints durante aproximadamente tres semanas**. Las historias se registran aquí tal como están asignadas en el plan.

## Sprint 1 — especificación y estructura

- Constitución: problema, alcance, objetivo, equipo, roles, límites, Definition of Done.
- Especificación SDD con historias, criterios y requisitos funcionales/no funcionales.
- Reglas RN-01 a RN-20 y restricciones.
- Modelo ER de siete entidades, claves y cardinalidades.
- Plan de tareas y aspectos pendientes de confirmar por el Product Owner.

## Sprint 2 — usuarios y recursos

| ID | Historia | Perfil |
|---|---|---|
| HU-01 | Iniciar sesión con credenciales institucionales | Todos |
| HU-02 | Cerrar sesión y ver navegación por rol | Todos |
| HU-03 | Registrar/editar cuentas institucionales, sin duplicar correo | Administrador |
| HU-04 | Asignar roles y activar/desactivar cuentas | Administrador |
| HU-05 | Crear/modificar categorías | Administrador |
| HU-06 | Registrar/editar/retirar recursos | Administrador |
| HU-07 | Asignar responsable a recurso | Administrador |
| HU-08 | Buscar equipos/espacios | Estudiante |
| HU-09 | Consultar disponibilidad por fechas/horas | Estudiante |
| HU-13 | Consultar recursos para clases | Docente |
| HU-16 | Consultar recursos asignados | Encargado |

## Sprint 3 — reservas y préstamos

| ID | Historia | Perfil |
|---|---|---|
| HU-10 | Solicitar reservas | Estudiante |
| HU-11 | Consultar estado de reservas propias | Estudiante |
| HU-12 | Cancelar reservas propias permitidas | Estudiante |
| HU-14 | Solicitar recursos para actividades académicas | Docente |
| HU-15 | Consultar/cancelar reservas propias | Docente |
| HU-17 | Aprobar/rechazar solicitudes ordinarias | Encargado |
| HU-18 | Registrar entrega de equipos | Encargado |
| HU-19 | Registrar devolución | Encargado |
| HU-20 | Registrar daños e incidentes | Encargado |
| HU-21 | Actualizar estado operativo | Encargado |
| HU-22 | Validar códigos QR | Encargado |
| HU-26 | Resolver excepciones: condicionado a aprobación y reglas del PO | Coordinador |
| HU-27 | Consultar QR aprobado propio | Estudiante / Docente |

## Sprint 4 — reportes y presentación

| ID | Historia | Perfil |
|---|---|---|
| HU-23 | Panel de indicadores | Coordinador |
| HU-24 | Informes con filtros | Coordinador |
| HU-25 | Exportar Excel | Coordinador |
| HU-28 | Historial de operaciones | Administrador / Coordinador |

## Control de alcance y decisiones

- **Incluido en código:** una implementación base de las operaciones más comunes de los sprints 2, 3 y 4 para demostrar el flujo completo; los procesos excepcionales HU-26 siguen sin definición contractual y **no se implementan**.
- **Sin servidor externo:** se sustituye PostgreSQL remoto y despliegue Render por H2 en archivo local, solo en esta versión.
- **Pendiente:** aprobación formal del plan SDD, validación real en STS y resultados de ejecución del conjunto de pruebas.
