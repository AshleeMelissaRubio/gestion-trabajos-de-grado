# Gestión de Trabajos de Grado — Hexagonal Architecture & DDD

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL_Aiven-SSL_Enabled-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal_%26_DDD-2EA44F?style=for-the-badge)

Aplicación de escritorio y consola desarrollada en **Java** bajo los principios de **Arquitectura Hexagonal (Puertos y Adaptadores)**, **Domain-Driven Design (DDD)** y **Clean Code**. Permite la gestión integral (CRUDL) de usuarios, profesores y trabajos de fin de carrera (TFC), la ejecución de consultas analíticas del modelo **CEA**, la exportación de reportes en **JSON, Excel y PDF**, y el envío de notificaciones HTML por correo electrónico mediante **SMTP**, conectada a una base de datos remota **MySQL en Aiven** con cifrado SSL.

---

## Módulos Implementados

- **Gestión de Usuarios (`Users`):** Registro, autenticación, control de acceso y administración de roles.
- **Gestión de Profesores (`Teachers`):** Operaciones CRUDL completas con validaciones de dominio (*Value Objects*), eventos y excepciones personalizadas.
- **Gestión de Trabajos de Grado (`TFC`):** Administración de proyectos de fin de carrera, asignación y seguimiento bajo reglas de negocio encapsuladas en el dominio.
- **Consultas Analíticas CEA, Exportación y Notificaciones (`Reports`):**
  - Ejecución de 5 consultas SQL analíticas mediante JDBC puro y `PreparedStatement`.
  - Exportación multi-formato (`JSON`, `EXCEL`, `PDF`) implementada con el **Patrón Strategy** hacia el directorio `reports/`.
  - Envío opcional de resumen en formato HTML vía **SMTP** (`JavaMail`) desacoplado y tolerante a fallos.

---

## Arquitectura del Proyecto

El código está desacoplado en tres capas principales dentro de `src/main/java/com/jcaa/usersmanagement`:

```text
├── domain/                       # Núcleo del negocio (sin dependencias externas)
│   ├── model/                    # Entidades raíz (UserModel, TeacherModel, TfcModel, EmailDestinationModel)
│   ├── valueobject/              # Objetos de valor inmutables y validaciones
│   ├── event/                    # Eventos de dominio
│   └── exception/                # Excepciones de negocio
├── application/                  # Orquestación de casos de uso
│   ├── port/in/                  # Puertos de entrada (interfaces de casos de uso)
│   ├── port/out/                 # Puertos de salida (repositorios, EmailSenderPort, ReportExporterPort)
│   ├── dto/                      # Objetos de transferencia de datos (CeaQueryResultDto)
│   └── service/                  # Servicios de aplicación (ReportNotificationService, etc.)
└── infrastructure/               # Detalles técnicos y adaptadores
    ├── adapter/
    │   ├── persistence/          # Adaptadores JDBC (MySQL) y consultas analíticas CEA
    │   ├── export/               # Estrategias de exportación (JsonReportExporter, ExcelReportExporter, PdfReportExporter)
    │   └── email/                # Adaptador SMTP (JavaMailEmailSenderAdapter)
    ├── config/                   # Configuración de conexión y propiedades (AppProperties, DatabaseConfig)
    └── entrypoint/               # Interfaces de usuario (Swing y CeaQueriesCli)
```

---

## Consultas SQL Implementadas (CEA - Ejercicio 35)

Todas las consultas se ejecutan desde el menú de consola (`Opción [4]`) mediante **JDBC puro** y **`PreparedStatement`** contra la base de datos remota en Aiven:

### 1. Consultar T.F.C. por estado *(Filtro parametrizado)*
- **Enunciado del CEA (Consultas sobre los T.F.C. #2):** *"Mostrar los T.F.C. en curso, es decir, aquellos que aún no han sido defendidos."* (Adaptado al campo `status`: `PROPOSED`, `APPROVED`, `REJECTED`).
- **Filtro que recibe:** `status` (`String` ingresado por consola, ej. `PROPOSED` o `APPROVED`).
- **Resultado esperado:** Lista `id`, `title`, `description`, `advisor_id`, `status` y `created_at` de los trabajos que coincidan con el estado consultado.
- **SQL con `PreparedStatement`:**
  ```sql
  SELECT id, title, description, advisor_id, status, created_at
  FROM tfcs
  WHERE status = ?;
  ```

### 2. Listado de T.F.C. según el año de inicio *(Filtro parametrizado por fecha)*
- **Enunciado del CEA (Consultas sobre los T.F.C. #6):** *"Obtener un listado de T.F.C. según el año de inicio."*
- **Filtro que recibe:** `anio` (`int` ingresado por consola, ej. `2025` o `2026`).
- **Resultado esperado:** Retorna `id`, `title`, `description`, `status` y `created_at` de los T.F.C. registrados cuyo año en `created_at` coincida con el parámetro ingresado.
- **SQL con `PreparedStatement`:**
  ```sql
  SELECT id, title, description, status, created_at
  FROM tfcs
  WHERE YEAR(created_at) = ?;
  ```

### 3. Detalle de T.F.C. junto con los datos de su profesor director *(Cruce entre tablas `JOIN` + filtro parametrizado)*
- **Enunciado del CEA (Consultas sobre los Profesores #3):** *"Mostrar el profesor que ha dirigido el T.F.C. de un alumno específico"* (adaptado al cruce entre trabajos y directores filtrando por DNI del docente).
- **Filtro que recibe:** `dniProfesor` (`String` ingresado por consola, ej. `12345678A`).
- **Resultado esperado:** Muestra `tfc_id`, `title`, `status`, `teacher_dni` y `teacher_name` de los trabajos dirigidos por el profesor correspondiente al DNI consultado.
- **SQL con `PreparedStatement`:**
  ```sql
  SELECT f.id AS tfc_id, f.title, f.status, t.dni AS teacher_dni, t.name AS teacher_name
  FROM tfcs f
  INNER JOIN teachers t ON f.advisor_id = t.id
  WHERE t.dni = ?;
  ```

### 4. Cantidad de T.F.C. dirigidos por cada profesor *(Cruce entre tablas `LEFT JOIN` + Agregación `COUNT` y `GROUP BY`)*
- **Enunciado del CEA (Consultas sobre los T.F.C. #7):** *"Mostrar la cantidad de T.F.C. dirigidos por cada profesor."*
- **Filtro que recibe:** Ninguno (reporte consolidado ordenado de mayor a menor).
- **Resultado esperado:** Devuelve `id`, `dni`, `name` y `total_tfcs` para cada profesor registrado en `teachers`, incluyendo `0` si aún no dirige ningún trabajo.
- **SQL:**
  ```sql
  SELECT t.id, t.dni, t.name, COUNT(f.id) AS total_tfcs
  FROM teachers t
  LEFT JOIN tfcs f ON t.id = f.advisor_id
  GROUP BY t.id, t.dni, t.name
  ORDER BY total_tfcs DESC;
  ```

### 5. Profesores que han dirigido más de N trabajos de grado *(Cruce `JOIN` + Agregación `HAVING` + filtro parametrizado)*
- **Enunciado del CEA (Consultas sobre los Profesores #2):** *"Obtener los profesores que han dirigido más de un T.F.C."*
- **Filtro que recibe:** `cantidadMinima` (`int` ingresado por consola, ej. `1` para obtener quienes tienen más de un T.F.C.).
- **Resultado esperado:** Lista `id`, `dni`, `name` y `total_tfcs` únicamente de los profesores cuyo conteo de trabajos dirigidos sea estrictamente mayor al valor `N` indicado.
- **SQL con `PreparedStatement`:**
  ```sql
  SELECT t.id, t.dni, t.name, COUNT(f.id) AS total_tfcs
  FROM teachers t
  INNER JOIN tfcs f ON t.id = f.advisor_id
  GROUP BY t.id, t.dni, t.name
  HAVING COUNT(f.id) > ?;
  ```

---

## Exportación de Reportes y Notificaciones SMTP

Después de ejecutar cualquiera de las 5 consultas en la consola (`Opción [4]`), la opción **`[6]`** permite exportar el resultado obtenido y notificar por correo:

1. **Exportación Multi-Formato (Patrón Strategy):**
   - **JSON (`.json`):** Estructura serializada con metadatos de la consulta, fecha de ejecución y arreglo de registros.
   - **Excel (`.xlsx`):** Libro generado con Apache POI que incluye cabecera estilizada, columnas autoajustadas y filas de resultados.
   - **PDF (`.pdf`):** Documento tabular generado con OpenPDF con título del reporte, marca de tiempo y tabla formateada.
   - Todos los reportes se almacenan automáticamente en la carpeta `reports/` con marca de tiempo (`<consulta>_<YYYYMMDD_HHmmss>.<ext>`), excluidos del control de versiones mediante `.gitignore`.

2. **Notificación SMTP Tolerante a Fallos:**
   - Tras guardar el archivo en `reports/`, la consola pregunta si se desea enviar una notificación por correo (`Y/N`).
   - En caso afirmativo, `ReportNotificationService` construye un resumen **HTML** (título de la consulta, fecha/hora, formato exportado y total de registros) y lo envía a través de `EmailSenderPort` (`JavaMailEmailSenderAdapter`).
   - **Resiliencia:** La exportación del archivo está completamente desacoplada del envío de correo. Si ocurre un fallo de red o autenticación SMTP, la excepción se captura y registra en consola (`[Notification Status] FAILED`), conservando intacto el archivo exportado en `reports/` sin interrumpir la ejecución.

---

## Configuración de Base de Datos y Correo (Variables de Entorno)

Por seguridad, las credenciales no están quemadas en el repositorio (`src/main/resources/application.properties` mantiene valores `changeme` como plantilla). `AppProperties` prioriza las variables de entorno del sistema antes de leer `application.properties`.

1. **Scripts SQL y Diagramas:**
   - `src/main/resources/schema.sql` (Script DDL con estructura de tablas y llaves foráneas).
   - `src/main/resources/data.sql` (Script DML con datos iniciales de prueba).
   - `docs/` (Diagrama Entidad-Relación y Modelo Relacional).

2. **Variables de Entorno:** Configura las siguientes variables en **Run → Edit Configurations... → Environment variables** en IntelliJ IDEA antes de iniciar `Main`:

| Variable | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `DB_HOST` | Host del servicio MySQL en Aiven | `mysql-xxxx.aivencloud.com` |
| `DB_PORT` | Puerto asignado por Aiven | `12345` |
| `DB_NAME` | Nombre de la base de datos | `defaultdb` |
| `DB_USERNAME` | Usuario de conexión a MySQL | `avnadmin` |
| `DB_PASSWORD` | Contraseña del servicio Aiven | `********` |
| `SMTP_HOST` | Servidor SMTP de salida | `smtp.gmail.com` |
| `SMTP_PORT` | Puerto SMTP (STARTTLS) | `587` |
| `SMTP_USERNAME` | Cuenta de correo remitente | `usuario@dominio.com` |
| `SMTP_PASSWORD` | Contraseña o clave de aplicación SMTP | `********` |
| `SMTP_FROM_ADDRESS` | Dirección visible del remitente | `usuario@dominio.com` |
| `SMTP_FROM_NAME` | Nombre visible del remitente | `Gestión de Usuarios` |

---

## Ejecución del Proyecto

1. Clona el repositorio:
   ```bash
   git clone [https://github.com/AshleeMelissaRubio/gestion-trabajos-de-grado.git](https://github.com/AshleeMelissaRubio/gestion-trabajos-de-grado.git)
   ```
2. Abre el proyecto en **IntelliJ IDEA** como proyecto Maven y espera a que descargue las dependencias.
3. Configura las variables de entorno anteriores en **Run → Edit Configurations...**.
4. Ejecuta la clase principal `com.jcaa.usersmanagement.Main`.
5. Para probar el módulo de reportes, selecciona la opción **`[4]`** en el menú de consola, ejecuta cualquiera de las consultas (**`[1]`–`[5]`**) y exporta/notifica con la opción **`[6]`**.

---

## Autora

- **Ashlee Melissa Rubio** — [@AshleeMelissaRubio](https://github.com/AshleeMelissaRubio)
