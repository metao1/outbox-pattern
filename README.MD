# 🚀 Outbox Pattern with CDC (Debezium) & Kafka

![outbox pattern diagram](outbox-pattern.svg)

This project demonstrates the **Outbox Pattern with Change Data Capture (CDC)** using:
- **Java 24**
- **Spring Boot 3.5.5**
- **PostgreSQL 16**
- **Apache Kafka 3.9**
- **Debezium 2.7** (Kafka Connect)

It solves the **dual write problem** in microservices: ensuring that **database changes** and **published Kafka events** remain consistent without relying on 2-phase commit.

---

## 📖 Problem Statement

In a typical microservice:
1. You write business data to a database (e.g., an `Order`).
2. You publish an event to Kafka (`OrderCreated`).

If the service crashes in between, you risk **inconsistent state** (e.g., order in DB but no Kafka event, or event without DB record).

**Solution → Outbox Pattern:**
- Write both the entity (`orders`) and an event (`outbox_event`) into the same DB transaction.
- Debezium reads the DB **WAL logs**, detects inserts into `outbox_event`, and publishes them to Kafka.
- Other services consume these events reliably.

---

## Architecture

```mermaid
flowchart LR
  Client[Client / API] --> OrderService
  OrderService[Order Service] --> DB[(Postgres Orders + Outbox Table)]
  DB --> Debezium[Debezium CDC Connector]
  Debezium --> Kafka[(Kafka Broker)]
  Kafka --> NotificationService[Notification Service]
  NotificationService --> Email[Email / Side Effects]
````

* **Order Service** → Handles HTTP requests, writes both `orders` and `outbox_event`.
* **Debezium** → Captures committed inserts from `outbox_event`.
* **Kafka** → Stores and distributes events (`outbox.event.orders` topic).
* **Notification Service** → Consumes events, sends notifications (simulated via logs).

---

## ⚙️ Setup & Run

### 1. Clone Repo

```bash
git clone https://github.com/metao1/outbox-pattern.git
cd outbox-cdc-demo
```

### 2. Start Infra (Postgres + Kafka + Debezium)

```bash
docker compose up -d
```

This will start:

* Postgres (5432)
* Kafka broker (9092)
* Kafka Connect with Debezium (8083)
* Kafka UI (8080)

### 3. Register Debezium Connector

```bash
curl --location 'http://localhost:8083/connectors' \
--header 'Content-Type: application/json' \
--data '{
    "name": "orders-outbox-connector",
    "config": {
      "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
      "database.hostname": "postgres",
      "database.port": "5432",
      "database.user": "postgres",
      "database.password": "postgres",
      "database.dbname": "orders",
      "topic.prefix": "dbserver1",
      "plugin.name": "pgoutput",

      "table.include.list": "public.outbox_event",
      "tombstones.on.delete": "false",
      "snapshot.mode": "initial",

      "transforms": "outbox",
      "transforms.outbox.type": "io.debezium.transforms.outbox.EventRouter",
      "transforms.outbox.table.expand.json.payload": "true",
      "transforms.outbox.route.by.field": "aggregatetype",
      "transforms.outbox.route.topic.replacement": "outbox.event.${routedByValue}",

      "key.converter": "org.apache.kafka.connect.storage.StringConverter",
      "value.converter": "org.apache.kafka.connect.json.JsonConverter",
      "value.converter.schemas.enable": "false"
    }
  }'
```

And you can check the connector status:

```bash
curl --location 'http://localhost:8083/connectors'
```

This connector watches the `outbox_event` table and publishes to Kafka topics.

### 4. Run Services

Start **Order Service** (port 8081):

```bash
./gradlew :order-service:bootRun
```

Start **Notification Service** (port 8082):

```bash
./gradlew :notification-service:bootRun
```

### 5. Test End-to-End

Create an order:

```bash
curl -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -d '{"customerEmail":"alice@example.com","totalAmount":49.99}'
```

Check logs of Notification Service:

```
[email] OrderCreated -> <orderId> (alice@example.com) total=49.99
```

Check Kafka UI ([http://localhost:8080](http://localhost:8080)) for messages in `outbox.event.orders`.

---

## 📜 License

MIT – free to use and modify.

