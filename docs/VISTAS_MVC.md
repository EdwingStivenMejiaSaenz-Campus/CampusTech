# Vistas MVC independientes

Se reemplazó la plantilla única `app.html`, que contenía 19 secciones condicionales, por 19 vistas HTML independientes. Con las dos páginas públicas se tienen 21 vistas de navegación y una plantilla de estructura común (22 archivos HTML en total).

## Rutas y plantillas

Todos los archivos de la última columna se encuentran en `src/main/resources/templates/`.

| Ruta GET | Controlador | Plantilla HTML |
|---|---|---|
| `/` | CommonController | `landing.html` |
| `/login` | CommonController | `login.html` |
| `/panel` | CommonController | `panel/dashboard.html` |
| `/catalogo` | CatalogController | `catalogo/catalog.html` |
| `/catalogo/{id}` | CatalogController | `catalogo/resource-detail.html` |
| `/reservas` | BookingController | `reservas/my-bookings.html` |
| `/reservas/nueva` | BookingController | `reservas/new-booking.html` |
| `/admin/usuarios` | AdminController | `admin/users.html` |
| `/admin/usuarios/nuevo` y `/admin/usuarios/{id}/editar` | AdminController | `admin/user-form.html` |
| `/admin/categorias` | AdminController | `admin/categories.html` |
| `/admin/recursos` | AdminController | `admin/admin-resources.html` |
| `/admin/recursos/nuevo` y `/admin/recursos/{id}/editar` | AdminController | `admin/resource-form.html` |
| `/gestion/recursos` | ManagerController | `gestion/manager-resources.html` |
| `/gestion/reservas` | ManagerController | `gestion/manager-bookings.html` |
| `/gestion/prestamos` | ManagerController | `gestion/manager-loans.html` |
| `/gestion/novedades` | ManagerController | `gestion/incidents.html` |
| `/gestion/qr/{token}` | ManagerController | `gestion/qr-verify.html` |
| `/coordinacion` | ReportsController | `coordinacion/coordination.html` |
| `/coordinacion/reportes` | ReportsController | `coordinacion/reports.html` |
| `/admin/auditoria` y `/coordinacion/auditoria` | AdminController / ReportsController | `auditoria/logs.html` |
| `/denegado` | CommonController | `errores/denied.html` |

Las rutas de alta y edición comparten su formulario porque usan los mismos campos. La auditoría comparte la misma vista entre dos rutas autorizadas. El QR PNG y la exportación Excel son respuestas de archivo y no necesitan HTML propio. Las solicitudes POST conservan sus redirecciones y su lógica original.

## Flujo MVC

1. El navegador solicita una ruta, por ejemplo `/catalogo`.
2. `CatalogController` consulta los repositorios y carga el `Model`.
3. `page(model, "catalogo/catalog", "Catálogo de recursos")` agrega el título y la clave del menú activo y devuelve `catalogo/catalog`.
4. Thymeleaf resuelve `templates/catalogo/catalog.html` y renderiza el documento HTML de la vista, que incluye por separado fragmentos estáticos de `fragments/layout.html` (menú, cabecera, alertas y pie).
5. El navegador recibe el HTML renderizado. El menú usa la clave `page` solo para resaltar la opción activa; no para seleccionar el contenido.

## Validación

Se incluye `CampusTechViewsTest.java`, con pruebas MockMvc para las 21 vistas, las variantes de edición y los cinco roles. Las pruebas usan H2 en memoria y verifican el nombre de la plantilla y el contenido renderizado de las vistas autenticadas.

Desde la raíz del proyecto, con Java 21 y Maven instalados:

```bash
mvn test
mvn spring-boot:run
```

Abrir `http://localhost:8080`.

La revisión estática de la migración comprueba que cada vista original conserva su contenido, que todos los nombres devueltos por los controladores tienen un archivo y que no quedan referencias ejecutables a la antigua plantilla. La ejecución de Maven queda pendiente en el equipo de destino.
