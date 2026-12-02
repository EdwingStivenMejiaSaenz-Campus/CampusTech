# 🎓 CampusTech

Sistema académico de gestión de recursos universitarios — Unidades Tecnológicas de Santander (UTS). Permite consultar, reservar y administrar espacios y equipos, gestionar préstamos, registrar novedades y consultar reportes mediante cinco roles.

> Estado de publicación: README inicial. El paquete de código fuente completo está preparado, pero todavía no se ha transferido a este repositorio. Las instrucciones siguientes corresponden al proyecto completo.

## Tecnologías
| Tecnología | Uso |
|---|---|
| Java 21 / Spring Boot 3.5.6 | Aplicación y servidor Tomcat integrado |
| Spring MVC / Thymeleaf | Controladores y vistas HTML independientes |
| Spring Data JPA / Hibernate | Persistencia y repositorios |
| Spring Security / BCrypt | Autenticación y autorización |
| H2 | Base de datos local persistente |
| ZXing / Apache POI | Códigos QR y exportación Excel |
| HTML, CSS, JavaScript | Interfaz web |
| Maven / JUnit / MockMvc | Compilación y pruebas |

## Instalación y ejecución

Requisitos: JDK 21, Maven 3.9 o compatible y Git. No se requiere servidor de base de datos externo.

```bash
git clone https://github.com/EdwingStivenMejiaSaenz-Campus/CampusTech.git
cd CampusTech
java -version
mvn -version
mvn clean test
mvn spring-boot:run
```

Abre <http://localhost:8080/login>. En Spring Tool Suite importa como **Existing Maven Projects**, actualiza Maven y ejecuta `CampusTechApplication` como Spring Boot App.

```bash
mvn clean package
java -jar target/campustech-1.0.0.jar
```

## Roles y cuentas de demostración

La primera ejecución con la tabla de usuarios vacía crea cinco cuentas, cuatro categorías, siete recursos y tres reservas ficticias. Contraseña local: `Campus123*`.

| Rol | Correo | Funciones |
|---|---|---|
| Administrador | admin@campustech.test | Usuarios, roles, categorías, recursos, operación, auditoría y reportes |
| Estudiante | estudiante@campustech.test | Catálogo, solicitudes y reservas propias |
| Docente | docente@campustech.test | Catálogo, solicitudes y reservas propias |
| Encargado | encargado@campustech.test | Recursos asignados, solicitudes, QR, préstamos y novedades |
| Coordinador | coordinador@campustech.test | Indicadores, reportes y exportación |

Credenciales exclusivamente de demostración local. No expongas la aplicación públicamente con estas cuentas activas.

## Arquitectura MVC
```mermaid
flowchart LR
 A[Navegador] --> B[Spring Security]
 B --> C[Controlador MVC]
 C --> D[Repositorios JPA]
 D --> E[(H2)]
 C --> F[Modelo de vista]
 F --> G[Thymeleaf HTML]
 G --> A
```

Cada controlador selecciona una vista por su nombre. El modelo entrega datos a Thymeleaf. Los fragmentos reutilizan la cabecera, menú, alertas y pie sin sustituir las vistas independientes.

```text
src/
  main/
    java/com/campustech/
      config/
      controller/
      model/
      repository/
    resources/
      application.properties
      static/
      templates/
        landing.html
        login.html
        panel/
        catalogo/
        reservas/
        admin/
        gestion/
        coordinacion/
        auditoria/
        errores/
        fragments/
  test/java/com/campustech/
docs/
datos/
.github/workflows/
pom.xml
```

## Rutas principales

| Ruta | Función |
|---|---|
| / y /login | Acceso público |
| /panel | Panel de usuario |
| /catalogo | Catálogo de recursos |
| /reservas | Reservas propias |
| /admin/usuarios | Administración de usuarios |
| /admin/categorias | Administración de categorías |
| /admin/recursos | Administración de recursos |
| /gestion/recursos | Recursos asignados |
| /gestion/reservas | Gestión de reservas |
| /gestion/prestamos | Préstamos |
| /gestion/novedades | Novedades |
| /coordinacion | Indicadores |
| /coordinacion/reportes | Reportes |

## Flujo de operación

1. El administrador registra categorías, recursos y responsables.
2. Estudiantes y docentes consultan el catálogo y solicitan reservas.
3. El encargado revisa las solicitudes y controla conflictos.
4. Las reservas aprobadas permiten generar QR y gestionar préstamos de equipos.
5. El encargado registra novedades.
6. Coordinación consulta indicadores, reportes y exportaciones Excel.

## Persistencia y seguridad

H2 crea `datos/campustech.mv.db` al iniciar. La configuración está en `src/main/resources/application.properties`. La base persiste entre reinicios. No versionar archivos de datos, secretos, archivos de compilación ni configuración privada. Detener la aplicación antes de respaldar la base.

Entidades: Usuario, Categoría, Recurso, Reserva, Préstamo, Novedad y RegistroActividad.

## Pruebas y solución de problemas

```bash
mvn clean verify
```

Las pruebas de humo y navegación comprueban rutas, autenticación y permisos. El resultado real debe consultarse en la consola o en GitHub Actions; no se declara una ejecución exitosa sin evidencia.

- Error 500: ejecutar `mvn clean spring-boot:run` y consultar la primera excepción `Caused by:`.
- Role ambiguo: usar importaciones explícitas de las anotaciones Spring y del enum `com.campustech.model.Role`.
- Puerto ocupado: detener la instancia anterior o configurar otro puerto.
- Dependencias: ejecutar `mvn -U clean test` con acceso a Maven Central.

## Documentación académica

El paquete completo incluye documentación de sprint, backlog, decisiones técnicas, modelo de datos, mapa de vistas MVC, corrección del error 500 y pruebas de demostración en `docs/`.

## Equipo

- Juan Esteban Lache García — Scrum Master.
- Edwing Stiven Mejía Saenz — Developer.

Proyecto académico destinado a ejecución local. El repositorio de GitHub no es una URL de despliegue de la aplicación.
