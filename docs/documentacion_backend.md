# DOCUMENTACIÓN TÉCNICA DEL BACKEND
## SIGI – Sistema de Gestión de Incapacidades

**Responsable:** Desarrollo del backend
**Tecnologías:** Java 21, Spring Boot 3.5.7, Maven, Spring Data JPA y PostgreSQL.

## 1. Objetivo

Desarrollar la lógica interna del sistema SIGI para permitir el registro, consulta, actualización y gestión de casos de incapacidades y licencias, mediante servicios, repositorios, entidades JPA y controladores REST.

## 2. Tecnologías utilizadas

- Java 21: lenguaje de programación.
- Spring Boot: estructura principal del backend.
- Maven: administración de dependencias y compilación.
- Spring Data JPA: acceso y persistencia de información.
- PostgreSQL: sistema de gestión de base de datos.
- Postman: pruebas de los endpoints REST.
- IntelliJ IDEA: entorno de desarrollo.

## 3. Estructura del backend

El proyecto se organiza en las siguientes capas:

- **Entities:** clases que representan las tablas de la base de datos.
- **Repositories:** interfaces para consultar y guardar información mediante JPA.
- **Services:** contienen las reglas de negocio y validaciones.
- **Controllers:** exponen los endpoints para la comunicación con otros componentes del sistema.

## 4. Módulos desarrollados

- Casos: registro, consulta y actualización de casos.
- Incapacidades: gestión de información de incapacidades.
- Licencias: gestión de información de licencias.
- Documentos: administración de documentos asociados a los casos.
- Rechazos y causales: registro y consulta de rechazos y sus causales.
- Historial de estados: consulta de cambios de estado de los casos.
- Alertas: generación, consulta y atención de alertas.
- Seguimiento: control de hitos de prolongación.
- Entidades: administración de entidades.
- Plazos de transcripción: configuración y gestión de plazos por entidad y tipo de novedad.
- Transcripciones, pagos y conciliación: funcionalidades del backend correspondientes a estos procesos.

## 5. Endpoints principales

**URL base de ejecución local:**

`http://localhost:8080`

| Método | Endpoint | Funcionalidad |
|---|---|---|
| GET | `/api/incapacidades` | Listar incapacidades |
| GET | `/api/incapacidades/{id}` | Consultar incapacidad |
| POST | `/api/incapacidades` | Registrar incapacidad |
| PUT | `/api/incapacidades/{id}` | Actualizar incapacidad |
| DELETE | `/api/incapacidades/{id}` | Eliminar incapacidad |
| GET | `/api/licencias` | Listar licencias |
| POST | `/api/licencias` | Registrar licencia |
| PUT | `/api/licencias/{id}` | Actualizar licencia |
| DELETE | `/api/licencias/{id}` | Eliminar licencia |
| GET | `/api/documentos` | Listar documentos |
| POST | `/api/documentos` | Registrar documento |
| GET | `/api/rechazos` | Listar rechazos |
| POST | `/api/rechazos` | Registrar rechazo |
| GET | `/api/entidades` | Listar entidades |
| GET | `/api/plazos-transcripcion` | Listar plazos de transcripción |
| GET | `/api/alertas/pendientes` | Consultar alertas pendientes |
| GET | `/api/alertas/caso/{idCaso}` | Consultar alertas de un caso |
| POST | `/api/alertas/generar-vencimientos` | Generar alertas de vencimiento |
| PUT | `/api/alertas/{idAlerta}/atender` | Marcar alerta como atendida |
| GET | `/api/seguimiento` | Consultar seguimiento de prolongaciones |
| GET | `/api/casos/{idCaso}/historial` | Consultar historial de estados |

*Nota: esta tabla contiene las rutas principales identificadas durante las pruebas. Para documentar todos los endpoints disponibles, se debe contrastar cada controlador del proyecto.*

## 6. Reglas y validaciones importantes

- Los identificadores deben ser válidos y positivos cuando corresponda.
- Se validan los campos obligatorios antes de registrar información.
- Se evita registrar alertas pendientes duplicadas del mismo tipo para un caso.
- Se evita registrar dos plazos para la misma entidad y tipo de novedad.
- Los plazos de transcripción deben tener una entidad y un tipo de novedad existentes en la base de datos.
- Al atender una alerta se registra su fecha de atención.
- Los cambios de estado de los casos generan registros en el historial.
- Las relaciones entre entidades respetan las claves foráneas definidas en PostgreSQL.

## 7. Ejecución del backend

1. Abrir el proyecto SIGI en IntelliJ IDEA.
2. Verificar la configuración de Java 21 y Maven.
3. Comprobar que PostgreSQL esté disponible y que la conexión esté configurada en `application.properties`.
4. Ejecutar la clase principal `IncapacidadesApplication`.
5. Verificar que Spring Boot inicie correctamente en el puerto 8080.
6. Utilizar Postman para enviar solicitudes a los endpoints.

## 8. Pruebas realizadas

Se realizaron pruebas mediante Postman para verificar operaciones de consulta, registro, actualización y eliminación en los módulos desarrollados.

También se verificaron:
- Generación y atención de alertas.
- Consulta del historial de estados.
- Seguimiento de hitos de prolongación.
- Validación de registros duplicados.
- Persistencia de información en PostgreSQL.

La compilación del proyecto finalizó correctamente con el resultado `BUILD SUCCESS`.

## 9. Repositorio oficial

Código fuente del proyecto:

https://github.com/mferb13/SIGI

**Resultado:** Backend desarrollado, compilado y publicado en el repositorio oficial del proyecto SIGI. 