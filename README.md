# Практическая работа 5

## Назначение каждого компонента и их взаимосвязи

| Компонент          | Назначение                                          |
|--------------------|-----------------------------------------------------|
| PostgreSQL         | База данных `users`. Таблицы: `users`, `orders`     |
| Grafana            | Дашборды и настройки Grafana                        |
| Prometheus         | Сбор метрик                                         |
| Debezium Connector | CDC коннектор                                       |
| Debezium UI        | UI-интерфейс для управления Debezium коннекторами   |
| Schema Registry    | Хранение схем AVRO                                  |
| Consumer           | Приложение-потребитель, для вывода данных в консоль |
| Kafka Connect      | Платформа для передачи данных между системами       |

### Настройки Debezium Connector:

```json
{
  "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
  "database.hostname": "postgres",
  "database.port": "5432",
  "database.user": "postgres-user",
  "database.password": "postgres-pw",
  "database.dbname": "customers",
  "database.server.name": "customers",
  "slot.name": "debezium_slot",
  "table.include.list": "public.users,public.orders",
  "snapshot.mode": "initial",
  "decimal.handling.mode": "precise",
  "include.schema.changes": "true",
  "heartbeat.interval.ms": "10000",
  "transforms": "unwrap",
  "transforms.unwrap.type": "io.debezium.transforms.ExtractNewRecordState",
  "transforms.unwrap.drop.tombstones": "false",
  "transforms.unwrap.delete.handling.mode": "rewrite",
  "topic.prefix": "users",
  "topic.creation.enable": "true",
  "topic.creation.default.replication.factor": "-1",
  "topic.creation.default.partitions": "-1",
  "skipped.operations": "none"
}
```

## Как запустить
 Для развертывания всех сервисов запустите Docker-compose
```sh
    docker-compose up -d 
```
Автоматически в PostgreSQL создадутся таблицы `user` и `orders`, которые будут автоматически заполнены.\
Так же будет автоматически зарегистрирован `Debezium Connector` для переливки данных из PostgreSQL в топики Kafka.

## Как проверить

1. Для начала ждем, пока все сервисы поднимутся в контейнерах.
2. Выполнить команду, для проверки работоспособности Debezium коннектора: 
```curl -s localhost:8083/connectors/pg-deb-connector/status | jq```\
   Должно быть `"state": "RUNNING"`.
3. Зайти в Kafka UI (http://localhost:8080/ui/clusters/kraft/all-topics?perPage=25) 
   Убедиться в том, что создались топики `users.public.orders` и `users.public.orders` с данными из PostgreSQL.
4. Для просмотра логов консьюмера выполнить команду: ``` docker logs consumer```

## Эксперимент

| Эксперимент | batch.max.rows | batch.size | linger.ms | compression.type | buffer.memory | Source Record <br/>Write Rate (кops/sec) |
|-------------|----------------|------------|-----------|------------------|---------------|------------------------------------------|
| 1           | 100            | 500        | 0         | none             | 33554432      | 24                                       |
| 2           | 500            | 63000      | 0         | none             | 33554432      | 175                                      |
| 3           | 500            | 126000     | 20        | snappy/1         | 33554432      | 175                                      |
| 4           | 1000           | 126000     | 20        | snappy/1         | 33554432      | 175                                      |
| 5           | 500            | 300000     | 200       | none             | 33554432      | 175                                      |
