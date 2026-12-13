# UNIVERSIDAD SANTO TOMÁS - SECCIONAL TUNJA
## Facultad de Ingeniería de Sistemas
### Desarrollo Orientado a Servicios 2026-2 | Taller API REST - TomasLendAPI

API REST desarrollada con **Quarkus 3.39**, **Hibernate ORM / Panache** y **Jakarta REST (RESTEasy Reactive)** para la gestión de equipos, estudiantes y préstamos del departamento de TIC de la Universidad Santo Tomás.

---

## Problemática
El departamento de TIC de la Universidad Santo Tomás presta equipos (portátiles, cámaras, sensores) a estudiantes para sus proyectos. La API permite:
1. Registrar y administrar los equipos (`equipment`).
2. Registrar y administrar a los estudiantes (`student`).
3. Controlar los préstamos (`loan`), descontando stock al prestar, reintegrando stock al devolver, rechazando datos incompletos y notificando con mensajes claros (HTTP 400 y HTTP 404) en casos de error o no existencia.

---

## Modelo de Base de Datos

- **`equipment`**: `id` (PK), `code` (Unique), `name`, `stock`.
- **`student`**: `id` (PK), `name`, `email` (Unique), `program`.
- **`loan`**: `id` (PK), `loan_date`, `return_date`, `quantity`, `equipment_id` (FK), `student_id` (FK).

---

## Ejecución del Proyecto

### Requisitos Previos
- Java 21+
- Maven 3.9+ (o usar `./mvnw` incluido)

### Modo Desarrollo (Dev Mode)
El perfil `dev` usa MySQL local (XAMPP): base `lends` en `localhost:3306`, usuario `root` sin contraseña.
Para iniciar la API en vivo con autorecarga:
```bash
./mvnw quarkus:dev
```
La API estará disponible en `http://localhost:8085`.
La interfaz Dev UI estará en `http://localhost:8085/q/dev/`.

### Ejecución de Pruebas Unitarias e Integración
```bash
./mvnw test
```

Las pruebas usan H2 en memoria (perfil `test`), así que no necesitan MySQL ni PostgreSQL.

### Perfiles y base de datos
| Perfil | Cuándo | Base de datos |
| --- | --- | --- |
| `dev` | `./mvnw quarkus:dev` | MySQL local (`jdbc:mysql://localhost:3306/lends`) |
| `test` | `./mvnw test` / `verify` | H2 en memoria |
| `prod` | jar empaquetado e imagen Docker | PostgreSQL desde `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |

En producción la API escucha en `0.0.0.0` y en el puerto de la variable `PORT` (8085 por defecto).
El estado de salud está en `/q/health/live` (la app responde) y `/q/health/ready` (incluye la base de datos).

---

## Deploy en Render + Neon (gratis)

El repositorio incluye un `Dockerfile` multi-stage (Maven + Temurin 21, ejecución en JRE 21 Alpine)
y un Blueprint de Render (`render.yaml`) con un web service Docker gratuito y health check en `/q/health/live`.

1. **Neon**: crea un proyecto (región AWS US West 2 / Oregon, la misma del servicio en Render).
   En **Connect** copia la cadena de conexión, con esta forma:
   `postgresql://<usuario>:<contraseña>@<host>/<base>?sslmode=require&channel_binding=require`.
2. Sepárala en las tres variables:
   - `DB_URL` = `jdbc:postgresql://<host>/<base>?sslmode=require`
     (antepón `jdbc:` y quita `<usuario>:<contraseña>@`; los parámetros finales pueden quedarse).
   - `DB_USERNAME` = `<usuario>`
   - `DB_PASSWORD` = `<contraseña>`
3. **Render**: **New > Blueprint**, conecta el repositorio de GitHub y elige la rama a desplegar.
4. Completa las variables que pide Render: `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.
   `PORT` y la memoria de la JVM ya están configurados.
5. Pulsa **Apply** y espera el build de Docker y el primer arranque. Las tablas se crean solas
   (`quarkus.hibernate-orm.database.generation=update`). Prueba con
   `https://<servicio>.onrender.com/api/equipments`.

Límites del plan gratuito: el servicio se duerme tras 15 minutos sin tráfico y la siguiente petición
tarda cerca de un minuto en despertarlo; el cómputo gratuito de Neon también se suspende cuando no se usa
y se reanuda con la siguiente consulta.

Para probar la imagen en local:
```bash
docker build -t tomaslendapi .
docker run --rm -p 8085:8085 \
  -e DB_URL='jdbc:postgresql://<host>/<base>?sslmode=require' \
  -e DB_USERNAME=<usuario> -e DB_PASSWORD=<contraseña> \
  tomaslendapi
```

---

## Endpoints de la API REST

### 1. Equipos (`/api/equipments`)
- `GET /api/equipments`: Listar todos los equipos.
- `GET /api/equipments/{id}`: Obtener equipo por ID (Retorna 404 si no existe).
- `GET /api/equipments/code/{code}`: Obtener equipo por su código único.
- `POST /api/equipments`: Registrar nuevo equipo (Valida campos vacíos y código duplicado).
- `PUT /api/equipments/{id}`: Actualizar datos de un equipo.
- `DELETE /api/equipments/{id}`: Eliminar un equipo (Impide eliminar si tiene préstamos activos).

### 2. Estudiantes (`/api/students`)
- `GET /api/students`: Listar todos los estudiantes.
- `GET /api/students/{id}`: Obtener estudiante por ID (Retorna 404 si no existe).
- `POST /api/students`: Registrar nuevo estudiante (Valida email válido y no duplicado).
- `PUT /api/students/{id}`: Actualizar información de un estudiante.
- `DELETE /api/students/{id}`: Eliminar un estudiante.

### 3. Préstamos (`/api/loans`)
- `GET /api/loans`: Listar todos los préstamos.
- `GET /api/loans/{id}`: Obtener préstamo por ID.
- `GET /api/loans/student/{studentId}`: Listar préstamos de un estudiante específico.
- `GET /api/loans/equipment/{equipmentId}`: Listar préstamos de un equipo específico.
- `POST /api/loans`: Registrar préstamo de equipo:
  - Valida que el estudiante exista (Error 404).
  - Valida que el equipo exista (Error 404).
  - Valida que `quantity <= stock` disponible (Error 400).
  - Descuenta la cantidad solicitada del stock del equipo.
- `PUT /api/loans/{id}/return`: Devolver equipo prestado:
  - Registra la fecha de devolución (`return_date`).
  - Reintegra automáticamente la cantidad prestada al stock del equipo.
  - Retorna Error 400 si el préstamo ya había sido devuelto.
- `DELETE /api/loans/{id}`: Eliminar registro de préstamo.
