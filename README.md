# EventPass — Microservicio de Órdenes

Microservicio REST de **EventPass** encargado de registrar, consultar, actualizar y eliminar órdenes de compra.

El servicio está desarrollado con **Java 21**, **Spring Boot 4.1.1**, **Spring Web MVC**, **Spring Data JPA**, **Hibernate** y **Jakarta Bean Validation**.

Además de la persistencia de órdenes, el microservicio se integra con **Amazon SQS** para publicar eventos de nuevas órdenes y dispone de un flujo **CI/CD con GitHub Actions** para su despliegue en AWS.

Este repositorio forma parte del proyecto académico **EventPass**, desarrollado para la asignatura **Java: Diseño y Construcción de Soluciones Nativas en Nube (JVY0101)**.

---

## 1. Funcionalidades

El microservicio permite:

- Crear órdenes.
- Consultar todas las órdenes.
- Consultar una orden por ID.
- Actualizar una orden existente.
- Eliminar órdenes.
- Validar que `compradorId`, `eventoId` y `cantidad` sean obligatorios y positivos.
- Registrar automáticamente la fecha de creación.
- Asignar automáticamente el estado inicial `ACEPTADA_PENDIENTE_EMISION`.
- Persistir las órdenes en MySQL.
- Publicar un evento en Amazon SQS al registrar una nueva orden.
- Ejecutarse localmente mediante Docker Compose.
- Ejecutarse en una instancia Amazon EC2.
- Desplegar nuevas versiones automáticamente mediante GitHub Actions.
- Exponer el servicio en AWS mediante API Gateway, VPC Link y Application Load Balancer.

> El microservicio almacena los identificadores del comprador y del evento como valores numéricos. No implementa relaciones JPA directas con entidades pertenecientes a otros microservicios.

---

## 2. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje principal |
| Spring Boot 4.1.1 | Framework principal |
| Spring Web MVC | API REST |
| Spring Data JPA | Acceso a datos |
| Hibernate | ORM |
| Jakarta Bean Validation | Validaciones |
| MySQL | Persistencia |
| Maven / Maven Wrapper | Compilación y pruebas |
| Docker | Contenerización |
| Docker Compose | Ejecución local |
| Amazon EC2 | Ejecución cloud |
| Amazon SQS | Mensajería asíncrona |
| Amazon S3 | Almacenamiento del artefacto del pipeline |
| AWS Systems Manager | Actualización remota del servicio |
| Amazon API Gateway | Punto de entrada HTTP externo |
| Application Load Balancer | Distribución del tráfico hacia EC2 |
| Amazon CloudWatch | Monitoreo y logs |
| GitHub Actions | CI/CD |

---

## 3. Arquitectura del proyecto

El microservicio sigue una arquitectura por capas:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

Estructura principal:

```text
ep-ms-java-ordenes/
├── .github/
│   └── workflows/
│       └── ci-cd.yaml
│
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── Dockerfile
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/alonsoravanalrubenvelazquez/
│   │   │       └── ep_ms_java_ordenes/
│   │   │
│   │   │           ├── controller/
│   │   │           │   └── OrdenRestController.java
│   │   │           │
│   │   │           ├── service/
│   │   │           │   ├── OrdenService.java
│   │   │           │   └── OrdenServiceImpl.java
│   │   │           │
│   │   │           ├── repository/
│   │   │           │   └── OrdenRepository.java
│   │   │           │
│   │   │           ├── model/
│   │   │           │   └── Orden.java
│   │   │           │
│   │   │           └── EpMsJavaOrdenesApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
└── README.md
```

Pueden existir clases adicionales asociadas a la integración con AWS dependiendo de la versión actual del código.

---

## 4. Responsabilidad de las capas

- **Controller:** recibe las solicitudes HTTP y construye las respuestas REST.
- **Service:** implementa las operaciones y reglas de negocio.
- **Repository:** accede a la base de datos mediante `JpaRepository`.
- **Model:** representa la entidad `Orden`.
- **Integración AWS:** permite publicar eventos relacionados con órdenes en Amazon SQS.

---

## 5. Modelo de datos

La entidad principal es:

```text
Orden
```

y se almacena en la tabla:

```text
ordenes
```

### Campos

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador autogenerado |
| `compradorId` | `Long` | Identificador del comprador |
| `eventoId` | `Long` | Identificador del evento |
| `cantidad` | `Integer` | Número de entradas solicitadas |
| `fechaCreacion` | `LocalDateTime` | Fecha de creación |
| `estado` | `EstadoOrden` | Estado de la orden |

Los campos:

```text
compradorId
eventoId
cantidad
```

son obligatorios y deben tener valores positivos.

---

## 6. Estados de una orden

Los estados definidos son:

```text
ACEPTADA_PENDIENTE_EMISION
EMITIDA
RECHAZADA_SIN_CUPO
ERROR_EMISION
```

Si una orden se crea sin indicar su estado, se asigna automáticamente:

```text
ACEPTADA_PENDIENTE_EMISION
```

Flujo conceptual:

```text
                 ┌──────────────> EMITIDA
                 │
ACEPTADA_PENDIENTE_EMISION
                 │
                 ├──────────────> RECHAZADA_SIN_CUPO
                 │
                 └──────────────> ERROR_EMISION
```

Los estados disponibles representan el ciclo de procesamiento de una orden.

> Modificar el estado de una orden no implica por sí solo que se creen tickets en el microservicio de Tickets.

---

## 7. Requisitos

Para trabajar con el proyecto se recomienda disponer de:

- JDK 21.
- Git.
- Docker Desktop.
- Docker Compose.
- Maven o Maven Wrapper.
- Postman.
- Acceso a AWS para las funcionalidades cloud.

Comprobar Java:

```bash
java -version
```

Comprobar Docker:

```bash
docker version
```

---

## 8. Clonar el repositorio

```bash
git clone https://github.com/AlonsoRavanal/ep-ms-java-ordenes.git
```

Ingresar al proyecto:

```bash
cd ep-ms-java-ordenes
```

---

## 9. Compilación

En Windows:

```cmd
mvnw.cmd clean package
```

En Linux/macOS:

```bash
./mvnw clean package
```

Para ejecutar compilación y pruebas:

```cmd
mvnw.cmd clean verify
```

El artefacto generado se almacena dentro de:

```text
target/
```

---

## 10. Ejecución local

En ejecución local independiente, el servicio utiliza:

```text
Puerto: 8083
```

URL base:

```text
http://localhost:8083
```

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

---

## 11. Ejecución mediante Docker Compose

El repositorio de infraestructura de EventPass contiene un `docker-compose.yml` general.

Los componentes asociados a Órdenes son:

```text
ordenes
mysql-ordenes
```

El microservicio se expone localmente mediante:

```text
8083:8083
```

Desde el repositorio de infraestructura:

```bash
docker compose up -d
```

Comprobar:

```bash
docker compose ps
```

Una ejecución correcta debe mostrar:

```text
eventpass-ordenes-1         Up
eventpass-mysql-ordenes-1   Up (healthy)
```

Para detener los servicios:

```bash
docker compose down
```

---

## 12. Persistencia con MySQL

En el entorno Docker, Órdenes utiliza una base MySQL independiente.

Servicio:

```text
mysql-ordenes
```

La arquitectura local separa las bases por microservicio:

```text
Usuarios → mysql-usuarios
Eventos  → mysql-eventos
Órdenes  → mysql-ordenes
Tickets  → mysql-tickets
```

Esto evita compartir directamente la persistencia entre los distintos servicios.

---

## 13. Variables de entorno

La integración cloud utiliza variables de entorno.

### Región AWS

```env
AWS_REGION=us-east-1
```

### URL de Amazon SQS

```env
ORDENES_SQS_QUEUE_URL=<URL_DE_LA_COLA>
```

No se deben almacenar directamente en el repositorio:

- Access Keys.
- Secret Access Keys.
- Session Tokens.
- Contraseñas.
- Otros secretos.

---

## 14. Endpoints REST

URL base local:

```text
http://localhost:8083/api/ordenes
```

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/ordenes` | Listar órdenes |
| `GET` | `/api/ordenes/{id}` | Obtener orden por ID |
| `POST` | `/api/ordenes` | Registrar orden |
| `PUT` | `/api/ordenes/{id}` | Actualizar orden |
| `DELETE` | `/api/ordenes/{id}` | Eliminar orden |

---

## 15. Listar órdenes

```http
GET http://localhost:8083/api/ordenes
```

Resultado esperado:

```text
200 OK
```

La respuesta contiene una lista JSON.

Si todavía no existen registros, puede ser un arreglo vacío.

---

## 16. Crear una orden

```http
POST http://localhost:8083/api/ordenes
```

Body:

```json
{
  "compradorId": 1,
  "eventoId": 1,
  "cantidad": 2
}
```

Resultado esperado:

```text
201 Created
```

El servidor asigna:

- `id`
- `fechaCreacion`
- estado inicial

El estado inicial esperado es:

```text
ACEPTADA_PENDIENTE_EMISION
```

---

## 17. Publicación del evento en Amazon SQS

Después de registrar una orden correctamente, el microservicio publica un mensaje en Amazon SQS.

El flujo es:

```text
POST /api/ordenes
       ↓
OrdenRestController
       ↓
Persistencia MySQL
       ↓
Amazon SQS
```

El evento publicado corresponde al registro de una nueva orden.

Conceptualmente:

```json
{
  "evento": "ORDEN_REGISTRADA",
  "ordenId": 1
}
```

El contenido exacto puede incluir información adicional de la orden según la implementación vigente.

---

## 18. Integración asíncrona

La cola utilizada por EventPass es:

```text
eventpass-ordenes
```

El flujo cloud implementado es:

```text
Microservicio Órdenes
        ↓
Amazon SQS
        ↓
AWS Lambda
        ↓
CloudWatch
```

El microservicio actúa como:

```text
Productor
```

mientras que la función Lambda procesa los mensajes recibidos desde SQS.

Esta integración permite desacoplar el registro de la orden de su procesamiento posterior.

---

## 19. Consultar una orden por ID

```http
GET http://localhost:8083/api/ordenes/1
```

Resultado esperado para una orden existente:

```text
200 OK
```

Para un ID inexistente:

```text
404 Not Found
```

---

## 20. Actualizar una orden

```http
PUT http://localhost:8083/api/ordenes/1
```

Ejemplo:

```json
{
  "compradorId": 1,
  "eventoId": 1,
  "cantidad": 2,
  "estado": "EMITIDA"
}
```

Resultado esperado:

```text
200 OK
```

La fecha original de creación se conserva.

> Cambiar manualmente el estado a `EMITIDA` no crea tickets automáticamente en el microservicio de Tickets.

---

## 21. Eliminar una orden

```http
DELETE http://localhost:8083/api/ordenes/1
```

Resultado esperado:

```text
204 No Content
```

Una consulta posterior al mismo ID debería devolver:

```text
404 Not Found
```

---

## 22. Validaciones

### Cantidad negativa

```json
{
  "compradorId": 1,
  "eventoId": 1,
  "cantidad": -5
}
```

Resultado esperado:

```text
400 Bad Request
```

---

### Cantidad igual a cero

```json
{
  "compradorId": 1,
  "eventoId": 1,
  "cantidad": 0
}
```

Resultado esperado:

```text
400 Bad Request
```

---

### Comprador nulo

```json
{
  "compradorId": null,
  "eventoId": 1,
  "cantidad": 2
}
```

Resultado esperado:

```text
400 Bad Request
```

---

### IDs no positivos

```json
{
  "compradorId": 0,
  "eventoId": -1,
  "cantidad": 2
}
```

Resultado esperado:

```text
400 Bad Request
```

---

## 23. Códigos HTTP principales

| Código | Significado |
|---|---|
| `200 OK` | Consulta o actualización correcta |
| `201 Created` | Orden creada |
| `204 No Content` | Orden eliminada |
| `400 Bad Request` | Datos inválidos |
| `404 Not Found` | Orden inexistente |

---

## 24. Docker

El repositorio incluye un `Dockerfile` para generar la imagen.

Construcción:

```bash
docker build -t eventpass-ordenes:1.0 .
```

Comprobar imágenes:

```bash
docker images
```

En Docker Compose, el servicio debe exponer:

```text
0.0.0.0:8083->8083/tcp
```

---

## 25. Despliegue en AWS

El microservicio de Órdenes se utiliza como servicio desplegado en el entorno cloud de EventPass.

La arquitectura utilizada es:

```text
Cliente / Postman
        ↓
Amazon API Gateway
        ↓
VPC Link
        ↓
Application Load Balancer
        ↓
Amazon EC2
        ↓
Microservicio de Órdenes
        ↓
MySQL
```

Para la integración asíncrona:

```text
Microservicio de Órdenes
        ↓
Amazon SQS
        ↓
AWS Lambda
        ↓
CloudWatch
```

---

## 26. Ejecución en EC2

En el entorno AWS, el microservicio se ejecuta como un servicio administrado mediante `systemd`.

Comprobar estado:

```bash
sudo systemctl status eventpass-ordenes --no-pager
```

El resultado esperado es:

```text
active (running)
```

El servicio cloud utiliza el puerto interno:

```text
8080
```

Puede probarse directamente dentro de la EC2 mediante:

```bash
curl -i http://127.0.0.1:8080/api/ordenes
```

El resultado esperado es:

```text
HTTP/1.1 200
```

---

## 27. API Gateway

El acceso externo al servicio cloud se realiza mediante **Amazon API Gateway**.

Rutas principales:

```text
ANY /api/ordenes
ANY /api/ordenes/{id}
```

El flujo de red es:

```text
Internet
    ↓
API Gateway
    ↓
VPC Link
    ↓
Application Load Balancer
    ↓
Target Group
    ↓
EC2 :8080
```

El puerto del backend puede mantenerse restringido al tráfico proveniente del Load Balancer en lugar de exponer directamente la aplicación a Internet.

---

## 28. Prueba cloud

La URL exacta de API Gateway depende del entorno AWS desplegado.

Ejemplo:

```http
GET https://<API_GATEWAY_URL>/api/ordenes
```

Resultado esperado:

```text
200 OK
```

Crear una orden:

```http
POST https://<API_GATEWAY_URL>/api/ordenes
```

Body:

```json
{
  "compradorId": 1,
  "eventoId": 1,
  "cantidad": 2
}
```

Resultado esperado:

```text
201 Created
```

---

## 29. Flujo end-to-end

Una creación de orden en AWS recorre el siguiente flujo:

```text
Postman
   ↓
API Gateway
   ↓
VPC Link
   ↓
Application Load Balancer
   ↓
EC2
   ↓
Microservicio Órdenes
   ↓
MySQL
   ↓
Amazon SQS
   ↓
AWS Lambda
   ↓
CloudWatch
```

Este flujo permite comprobar tanto la persistencia síncrona de la orden como el procesamiento asíncrono del evento generado.

---

## 30. CI/CD con GitHub Actions

El repositorio contiene:

```text
.github/workflows/ci-cd.yaml
```

El pipeline automatiza:

```text
Push
  ↓
Checkout
  ↓
Java 21
  ↓
Build
  ↓
Tests
  ↓
Generación del JAR
  ↓
Artefacto
  ↓
Amazon S3
  ↓
AWS Systems Manager
  ↓
Amazon EC2
  ↓
Reinicio del servicio
  ↓
Verificación HTTP
```

---

## 31. Build y test

GitHub Actions ejecuta Maven para compilar y probar el servicio.

Conceptualmente:

```bash
mvn -B clean verify
```

Si las pruebas son exitosas, se genera el JAR utilizado por el job de despliegue.

---

## 32. Publicación del artefacto

La nueva versión se almacena en Amazon S3.

Cada despliegue utiliza el identificador del commit para mantener trazabilidad entre:

```text
Código fuente
    ↓
Commit Git
    ↓
JAR
    ↓
Versión desplegada
```

---

## 33. Despliegue mediante AWS Systems Manager

Después de publicar el JAR, GitHub Actions envía instrucciones a la instancia EC2 mediante **AWS Systems Manager**.

El proceso:

1. Descarga la nueva versión del JAR.
2. Reemplaza el ejecutable anterior.
3. Conserva una copia de respaldo cuando corresponde.
4. Reinicia:

```text
eventpass-ordenes
```

5. Comprueba que el servicio responda correctamente.

Esto permite desplegar el microservicio sin realizar manualmente una conexión SSH durante cada actualización.

---

## 34. Variables de GitHub Actions

El pipeline utiliza variables de repositorio similares a:

```text
AWS_REGION
S3_BUCKET
EC2_INSTANCE_ID
HEALTH_URL
```

Las credenciales temporales de AWS se almacenan como GitHub Secrets y no deben incluirse en el código.

Ejemplos de secretos:

```text
AWS_ACCESS_KEY_ID
AWS_SECRET_ACCESS_KEY
AWS_SESSION_TOKEN
```

> Las credenciales temporales de entornos académicos pueden expirar y deben renovarse cuando corresponda.

---

## 35. Monitoreo

Amazon CloudWatch permite revisar:

- Invocaciones de la función Lambda.
- Errores.
- Duración de las ejecuciones.
- Logs.
- Mensajes procesados por la función serverless.

Después de crear una orden, el procesamiento del evento puede verificarse mediante los logs de Lambda.

Ejemplos de mensajes de aplicación:

```text
Lambda Orden iniciada
Mensaje recibido: ...
Orden procesada correctamente
```

---

## 36. Seguridad

La arquitectura cloud evita depender de la exposición directa del microservicio.

El tráfico externo sigue:

```text
Cliente
  ↓
API Gateway
  ↓
VPC Link
  ↓
Load Balancer
  ↓
EC2
```

Los Security Groups pueden restringir el puerto del microservicio para aceptar tráfico únicamente desde el Load Balancer.

No deben almacenarse en Git:

- Credenciales AWS.
- Contraseñas.
- Tokens.
- Secretos.
- Session Tokens.

---

## 37. Control de versiones

El proyecto utiliza:

```text
main
└── develop
    └── feature/*
```

### Ramas

- `main`: versión estable y desplegable.
- `develop`: integración.
- `feature/*`: desarrollo de funcionalidades.

Ejemplos:

```text
feature/sqs
feature/docker
feature/security
```

El flujo recomendado es:

```text
feature/*
    ↓
develop
    ↓
main
```

El `push` a `main` puede activar el proceso de despliegue configurado en GitHub Actions.

---

## 38. Integración con EventPass

El microservicio forma parte de:

```text
EventPass
│
├── Autenticación y Usuarios :8081
├── Eventos                  :8082
├── Órdenes                  :8083
└── Tickets                  :8084
```

En el entorno local, Docker Compose levanta los cuatro servicios junto con sus bases MySQL.

En el entorno cloud utilizado para la evaluación, el microservicio de Órdenes es el componente desplegado e integrado con API Gateway, SQS, Lambda y el pipeline CI/CD.

---

## 39. Repositorios relacionados

EventPass se distribuye entre:

- Microservicio de Autenticación y Usuarios.
- Microservicio de Eventos.
- Microservicio de Órdenes.
- Microservicio de Tickets.
- Repositorio de infraestructura, Docker Compose y función serverless.

---

## Proyecto académico

**Proyecto:** EventPass  
**Microservicio:** Órdenes  
**Asignatura:** Java: Diseño y Construcción de Soluciones Nativas en Nube — JVY0101
