# Corrección de renderizado de vistas

- Se eliminaron las composiciones dinámicas `shell(~{::section})` de las 19 vistas privadas. Cada una es un documento HTML completo e incluye cinco fragmentos por nombre fijo.
- Se sustituyó `#strings.split` (no es un método de la utilidad Strings de Thymeleaf) por `firstName`, calculado en Java.
- `CurrentUserView` centraliza los atributos del usuario autenticado con valores predeterminados para los elementos comunes.
- Se simplificaron los enlaces del panel según el rol.
- El cargador de datos de demostración usa una transacción y mantiene la condición de no cargar datos si ya existen usuarios.
- Las pruebas de navegación cubren las vistas y los paneles de los cinco roles; ambos conjuntos de pruebas usan H2 en memoria.

## Instalación limpia en Windows

1. Detener la aplicación anterior. Descomprimir esta versión en una carpeta nueva.
2. Si se requiere conservar la base de datos existente, copiar la carpeta `datos` desde la versión anterior con la aplicación detenida. No borrar el archivo H2 original.
3. Abrir una terminal en la carpeta que contiene `pom.xml` y ejecutar `mvn clean test`.
4. Ejecutar `mvn spring-boot:run` y entrar desde `http://localhost:8080/login`.
5. Si se usa Spring Tool Suite, importar como Existing Maven Project, actualizar Maven y limpiar el proyecto antes de iniciar.

Se realizó una revisión estática de rutas, HTML, fragmentos y acciones de formularios. No se pudo ejecutar Maven en el entorno de preparación porque no está instalado y no se pudo acceder al repositorio de dependencias. Sin la excepción original de la consola, no se puede confirmar que los errores detectados sean la única causa del HTTP 500.
