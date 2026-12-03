# Cine Luciérnaga

Aplicación web para la gestión de cartelera, funciones y reservas del Cine Luciérnaga.

## Requisitos

- Java 21
- Maven 3.9+ (o el wrapper `mvnw` incluido)
- MySQL 8.0+
- Navegador web actualizado

## Tecnologías

- Spring Boot 4.1.1 (Spring Web, Spring Data JPA, Spring Security, Thymeleaf, Validation)
- MySQL Driver, Lombok
- Bootstrap 5.3.3, Font Awesome 6.5.1 y jQuery 3.7.1 mediante WebJars

## Importar la base de datos

1. Abra MySQL Workbench y conéctese a su servidor local.
2. Abra el archivo `cine.sql` ubicado en la raíz del repositorio (File > Open SQL Script).
3. Ejecute todo el script (rayo). Se crea el esquema `cine` con datos de prueba.

Alternativa por consola:

```bash
mysql --default-character-set=utf8mb4 -u root -p < cine.sql
```

## Configuración

El archivo `src/main/resources/application.properties` usa variables de entorno con valores de ejemplo.
No se suben credenciales reales al repositorio.

| Variable | Valor de ejemplo | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/cine` | URL del esquema `cine` |
| `DB_USUARIO` | `usuario_ejemplo` | Usuario de MySQL |
| `DB_CLAVE` | `clave_ejemplo` | Contraseña de MySQL |

La validación del mapeo se realiza con `spring.jpa.hibernate.ddl-auto=validate`.

## Ejecución

Puerto elegido: **93** (`server.port=93`).

Git Bash:

```bash
export DB_USUARIO=root
export DB_CLAVE=su_clave_local
./mvnw spring-boot:run
```

También puede ejecutarse desde el IDE definiendo `DB_USUARIO` y `DB_CLAVE` en las variables de entorno de la configuración de ejecución.

Abra: http://localhost:93

## Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@cine.example | Cine2026! |
| USUARIO | usuario@cine.example | Cine2026! |

Después de iniciar sesión, ADMIN se redirige a `/pelicula/listado` (panel de administración) y USUARIO a `/cartelera/listado`.

## Funcionalidades

- Cartelera pública con funciones futuras y activas de películas activas, filtrable por rango de fechas, género y título.
- Contacto con formulario validado y confirmación en pantalla.
- Registro público con rol USUARIO y contraseñas cifradas con BCrypt.
- Reservas con validación de cupos bajo concurrencia (bloqueo pesimista), Mis reservas y cancelación propia antes de la función.
- Administración de películas, funciones y usuarios (crear, editar, consultar y desactivar).

## Estructura de paquetes

```
com.luciernaga.cine
├── config
├── controllers
├── domain
├── repository
├── service
└── serviceimpl
```
