# Users Management Desktop — Hexagonal Architecture & DDD

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL_Aiven-SSL_Enabled-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal_%26_DDD-2EA44F?style=for-the-badge)

Aplicación de escritorio desarrollada en **Java** bajo los principios de **Arquitectura Hexagonal (Puertos y Adaptadores)**, **Domain-Driven Design (DDD)** y **Clean Code**. Permite la gestión integral (CRUDL) y control de acceso de usuarios, profesores y trabajos de fin de carrera (TFC), conectada a una base de datos remota **MySQL en Aiven** con cifrado SSL.

---

## Módulos Implementados

* **Gestión de Usuarios (`Users`):** Registro, autenticación, control de acceso y administración de roles.
* **Gestión de Profesores (`Teachers`):** Operaciones CRUDL completas con validaciones de dominio (*Value Objects*), eventos y excepciones personalizadas.
* **Gestión de Trabajos de Grado (`TFC`):** Administración de proyectos de fin de carrera, asignación y seguimiento bajo reglas de negocio encapsuladas en el dominio.

---

## Arquitectura del Proyecto

El código está desacoplado en tres capas principales dentro de `src/main/java/com/jcaa/usersmanagement`:

```text
├── domain/               # Núcleo del negocio (sin dependencias externas)
│   ├── model/            # Entidades raíz (UserModel, TeacherModel, TfcModel)
│   ├── valueobject/      # Objetos de valor inmutables y validaciones
│   ├── event/            # Eventos de dominio
│   └── exception/        # Excepciones de negocio
├── application/          # Orquestación de casos de uso
│   ├── port/in/          # Puertos de entrada (interfaces de casos de uso)
│   ├── port/out/         # Puertos de salida (contratos de persistencia)
│   ├── dto/              # Objetos de transferencia de datos
│   └── service/          # Implementación de servicios de aplicación
└── infrastructure/       # Detalles técnicos y frameworks
    ├── adapter/          # Adaptadores JDBC (MySQL)
    ├── config/           # Configuración de conexión y propiedades (AppProperties, DatabaseConfig)
    └── entrypoint/       # Interfaz gráfica de escritorio (Swing)
```

---

## Configuración de Base de Datos Remota (Aiven MySQL)

Por seguridad, las credenciales no están quemadas en el repositorio (`application.properties` usa valores `changeme` por defecto). Para ejecutar la aplicación localmente:

1. **Scripts SQL:** Ejecuta en tu instancia de Aiven (`defaultdb`) los archivos ubicados en `src/main/resources/`:
   * `schema.sql` (estructura de tablas y llaves foráneas).
   * `data.sql` (datos iniciales de prueba).
2. **Variables de Entorno:** Configura las siguientes variables en tu configuración de ejecución de IntelliJ IDEA antes de iniciar `Main`:

| Variable | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `DB_HOST` | Host del servicio MySQL en Aiven | `mysql-xxxx.aivencloud.com` |
| `DB_PORT` | Puerto asignado por Aiven | `12345` |
| `DB_NAME` | Nombre de la base de datos | `defaultdb` |
| `DB_USER` | Usuario de conexión | `avnadmin` |
| `DB_PASSWORD` | Contraseña del servicio Aiven | `********` |

---

## Ejecución del Proyecto

1. Clona el repositorio:
   ```bash
   git clone [https://github.com/AshleeMelissaRubio/users-management-desktop-hexagonal-ddd.git](https://github.com/AshleeMelissaRubio/users-management-desktop-hexagonal-ddd.git)
   ```
2. Abre el proyecto en **IntelliJ IDEA** como proyecto Maven y espera a que descargue las dependencias.
3. Configura las variables de entorno en **Run → Edit Configurations...**.
4. Ejecuta la clase principal `com.jcaa.usersmanagement.Main`.

---

## Autora

* **Ashlee Melissa Rubio** — [@AshleeMelissaRubio](https://github.com/AshleeMelissaRubio)
