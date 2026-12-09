# Backend Banco Cloud: gestión de cheques con RabbitMQ y Kafka

Monorepo Maven con 5 microservicios Spring Boot (Java 17). Se integra con AWS Cognito (IDaaS),
AWS API Gateway (API Manager), una base de datos MySQL en AWS RDS, un clúster RabbitMQ y una arquitectura Kafka.

| Módulo | Puerto | Rol |
|---|---|---|
| `ms-cheques` | 8081 | API REST de cheques. Productor de eventos (RabbitMQ y Kafka). MySQL + JWT |
| `ms-notificaciones` | 8082 | Consumidor RabbitMQ (ACK manual y DLQ) y consumidor Kafka (auditoría y métricas) |
| `ms-rabbit-admin` | 8083 | API REST para crear/eliminar colas y exchanges y crear bindings. JWT (ADMIN) |
| `ms-kafka-admin` | 8084 | API REST para administrar tópicos, configuraciones y consumer groups. JWT (ADMIN). Crea los tópicos al arrancar |
| `ms-analitica` | - | Consume `cheques.eventos` y publica `cheques.metricas`. Reintentos y DLT |

RabbitMQ se usa para las notificaciones (ACK manual y DLQ). Kafka transmite los eventos de cheques para
analítica y auditoría. Si Kafka falla, el cheque se guarda igual y RabbitMQ sigue notificando.

## Arquitectura

```
Frontend (Angular) --JWT--> API Gateway --> ms-cheques --> MySQL (RDS)
                                              |-- RabbitMQ --> ms-notificaciones --> DLQ (log)
                                              '-- Kafka cheques.eventos --> ms-analitica --> cheques.metricas
                                                                        '--> ms-notificaciones (auditoría)
                                                                        '--> cheques.eventos.DLT (errores)
Cognito (IDaaS): login del frontend y emisión del JWT, validado por cada microservicio REST.
```

| Tópico | Particiones | Réplicas | Cleanup | Retención |
|---|---|---|---|---|
| `cheques.eventos` | 3 | 3 | delete | 7 días |
| `cheques.metricas` | 3 | 3 | compact | - |
| `cheques.eventos.DLT` | 3 | 3 | delete | 30 días |

## Infraestructura (Docker Compose)

| Archivo | Qué levanta |
|---|---|
| `docker-compose.rabbitmq.yml` | Clúster RabbitMQ de 2 nodos (5672/15672 y 5673/15673, usuario `admin`) |
| `docker-compose.kafka.yml` | 3 nodos Zookeeper y 3 brokers Kafka (9092, 9093, 9094) |
| `docker-compose.kafka-ui.yml` | Kafka-UI en http://localhost:8090 |
| `docker-compose.prod.yml` | Despliegue en AWS EC2: RabbitMQ, microservicios y frontend con Caddy |

```powershell
docker compose -f docker-compose.rabbitmq.yml up -d
docker compose -f docker-compose.kafka.yml up -d
docker compose -f docker-compose.kafka-ui.yml up -d
```

Verificar el clúster de RabbitMQ: `docker exec banco-rabbit-1 rabbitmqctl cluster_status`.

## Cómo ejecutar

1. Copiar `env.example.ps1` a `env.ps1` y completar los datos (`env.ps1` no se sube al repositorio).
2. Levantar la infraestructura (sección anterior) y esperar unos 40 segundos.
3. Arrancar los 5 microservicios: `./start-all.ps1`
   (o uno a uno: `. .\env.ps1; mvn -pl <modulo> spring-boot:run`).
4. Compilar y ejecutar las pruebas: `mvn clean verify`

Variables de entorno: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_ISSUER_URI`, `JWT_ROLES_CLAIM`
(claim con los roles `USER` / `ADMIN`; en Cognito es `cognito:groups`). Opcionales: `RABBIT_USER`, `RABBIT_PASS`
(por defecto `admin` / `admin123`) y `KAFKA_BOOTSTRAP` (por defecto `localhost:9092,localhost:9093,localhost:9094`).

## Seguridad

Cada microservicio REST es un *resource server* que valida el JWT de Cognito en cada petición (`SecurityConfig`).
Los roles se toman del claim configurado y se controlan con `hasRole`.

## Endpoints

**ms-cheques** (`Authorization: Bearer <JWT>`)
- `POST /api/cheques` (USER) · `GET /api/cheques/mios` (USER)
- `GET /api/cheques` (ADMIN)
- `PATCH /api/cheques/{id}/estado` (ADMIN) · `POST /api/cheques/{id}/devolucion` (ADMIN)

**ms-rabbit-admin** (ADMIN), base `/api/v1/rabbit-admin`
- `POST /queues` · `DELETE /queues/{name}`
- `POST /exchanges` · `DELETE /exchanges/{name}`
- `POST /bindings`

**ms-kafka-admin** (ADMIN), base `/api/v1/kafka-admin`
- `POST /topics` · `GET /topics` · `GET /topics/{name}` · `DELETE /topics/{name}`
- `PATCH /topics/{name}/config` · `PUT /topics/{name}/partitions`
- `GET /consumer-groups` · `GET /consumer-groups/{groupId}` · `DELETE /consumer-groups/{groupId}`

## Cómo demostrar la DLQ (RabbitMQ)

En el panel de RabbitMQ (Queues, `cheque.emitido.queue`, Publish message) publica un JSON con `"monto": -5`.
El consumidor lo rechaza, el mensaje pasa a `cheque.emitido.dlq` y `DeadLetterConsumer` lo registra en el log.

## Cómo demostrar la DLT (Kafka)

En Kafka-UI (Topics, `cheques.eventos`, Produce Message) publica
`{"chequeId":99,"clienteId":"c1","monto":-5,"tipoEvento":"EMITIDO"}`. `ms-analitica` lo rechaza sin reintentos,
lo envía a `cheques.eventos.DLT` y lo registra en el log.