# Data Model: M0 — Фундамент

M0 не меняет структуру данных, а фиксирует текущую в `V1__baseline.sql`. Источник — сущности JPA;
перед утверждением сверяется с `pg_dump --schema-only` рабочей БД.

| Таблица | Поля | Ограничения |
|---|---|---|
| `app_users` | `id`, `email`, `password_hash`, `role` | PK `id`; `email` NOT NULL UNIQUE; `password_hash` NOT NULL; `role` NOT NULL, `USER` или `ADMIN` |
| `sensor` | `sensor_id`, `device_id`, `location`, `name`, `owner_id` | PK `sensor_id`; `device_id` UNIQUE; `owner_id` → `app_users.id`, может быть NULL |
| `measurement` | `id`, `sensor_id`, `type`, `value`, `timestamp` | PK `id`; `sensor_id` → `sensor.sensor_id`; `timestamp` NOT NULL |
| `invitation` | `id`, `token`, `email`, `expires_at`, `accepted_at` | PK `id`; `token` NOT NULL UNIQUE, длина 64; `email`, `expires_at` NOT NULL |
| `invitation_device_ids` | `invitation_id`, `device_id` | `invitation_id` → `invitation.id`; оба NOT NULL |
| `flyway_schema_history` | служебная | создаёт Flyway |

Все PK — `bigint` identity.

## Состояния БД при старте

| Состояние | Действие | Ожидание |
|---|---|---|
| Пустая | выполняется V1 | структура создана, `validate` проходит |
| Существующая без истории Flyway | V1 отмечается как baseline | таблицы и строки не меняются |
| Уже под Flyway | только новые миграции | повторный старт ничего не меняет |
| Структура не совпадает | `validate` падает | приложение не стартует, данные целы |

Принятую миграцию править нельзя, исправление — новой миграцией.
