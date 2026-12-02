# Decisiones técnicas de CampusTech

| Decisión | Motivo | Observación |
|---|---|---|
| Java 21 + Spring Boot | Stack académico del documento. | Spring Boot 3.5.6, conforme al ejemplo `Club.zip`. |
| Spring MVC + Thymeleaf | Formularios y vistas renderizadas en servidor. | No SPA, no API REST. |
| Spring Data JPA | Relaciones del MER y repositorios. | Sin capa/carpeta `service`. |
| Spring Security | Restringir rutas reales, no solo menús. | Cinco roles y passwords BCrypt. |
| H2 de archivo local | Solicitud de no utilizar hosting ni servidor externo. | **Cambia** la propuesta inicial de PostgreSQL en línea y requiere conformidad docente si es obligatoria. |
| ZXing | Generar QR de un token de reserva aprobada. | El QR no contiene datos privados. |
| Apache POI | Exportar reportes Excel `.xlsx` válidos. | Solo perfiles autorizados. |
| CSS y JS locales | Página de aterrizaje y panel responsive sin CDN. | No se requieren servicios de diseño externos. |
| Spring Boot embedded Tomcat | La app corre en el propio computador. | No es un despliegue remoto: `localhost:8080`. |

## Estructura del código

```text
com.campustech/
  CampusTechApplication.java
  config/ (SecurityConfiguration, SeedData)
  model/ (7 entidades y enums)
  repository/ (Spring Data JPA)
  controller/ (MVC, formularios, validación, acciones, sin service)
resources/
  application.properties
  templates/
    landing.html, login.html
    panel/, catalogo/, reservas/, admin/, gestion/, coordinacion/, auditoria/, errores/
    fragments/layout.html (estructura comun)
  static/css/styles.css, static/js/app.js, static/favicon.svg
```

## Riesgos y límites

- Contraseñas demo publicadas en README solo para el ambiente local. Cambiarlas antes de exponer el sistema a una red pública.
- Para aprobar reservas concurrentes se usa `PESSIMISTIC_WRITE`; las pruebas de carga y de simultaneidad necesitan ejecución en el sistema destino.
- H2 es una base de datos válida para la demostración, pero no satisface literalmente la exigencia de PostgreSQL en línea del plan original.
- La demo se siembra solo la primera vez que la tabla de usuarios está vacía.
