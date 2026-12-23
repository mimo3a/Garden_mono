# Implementation Plan: M0 — Фундамент: сборка, CI, тесты

**Branch**: `001-m0-foundation` (рабочие ветки — `feature/<ID>-<кратко>`) | **Date**: 2026-12-23 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-m0-foundation/spec.md`

**Status**: одобрен Алексом 2026-12-23, кроме способа сборки L476 (D1): его Алекс выберет после проверки отладки в VS Code на отдельной копии проекта

## Summary

Каждый PR собирается и проверяется в GitHub Actions, деплой ждёт тестов. L476 собирается CMake без
IDE (свой CMake или CMake из CubeMX — D1, открыто). Backend получает тесты на настоящем PostgreSQL и миграции Flyway, frontend — ESLint и Vitest,
прошивка — хост-тесты и коды фатальных ошибок. Пароль БД уходит в `.env` на сервере.
Обоснования и альтернативы — [research.md](research.md).

## Technical Context

**Language/Version**: C11 (GCC 13.3), C++/Arduino (PlatformIO), Java 21, JavaScript (Node 20, как в Dockerfile)

**Primary Dependencies**: существующие + новые (таблица ниже)

**Storage**: PostgreSQL 16, миграции Flyway

**Testing**: CTest, JUnit 5 + Spring Boot Test + Testcontainers, Vitest

**Target Platform**: STM32L476RG, ESP32, Linux-сервер (Docker Compose), браузер

**Project Type**: монорепозиторий: две прошивки, web-сервис, web-приложение

**Performance Goals**: результат проверок PR не позже чем через 10 минут

**Constraints**: наблюдаемое поведение прошивки и API не меняется; данные БД не меняются; PR без секретов

**Scale/Scope**: 8 задач плана, 4 компонента, около 10 PR

### Новые зависимости (одобрены 2026-12-23)

| Компонент | Зависимость | Попадает в работу на сервере |
|---|---|---|
| backend | `flyway-core`, `flyway-database-postgresql` | да |
| backend | `spring-boot-testcontainers`, `testcontainers:postgresql`, `testcontainers:junit-jupiter` 1.21.4, `spring-security-test` | нет, только тесты |
| frontend | `vitest` 3, `eslint` 9, `@eslint/js`, `eslint-plugin-react`, `eslint-plugin-react-hooks`, `globals` | нет, только разработка |
| CI | `carlosperate/arm-none-eabi-gcc-action`, официальные `actions/*` | нет |
| компьютер Алекса | MinGW-w64 (по желанию, для локальных хост-тестов) | нет |

## Constitution Check

*Проверено до исследования и повторно после проектирования.*

| Принцип | Результат |
|---|---|
| I. Человек одобряет | Да. Сервер, CubeMX, плата, коммиты и защита веток — отдельные задачи с меткой «Алекс» |
| II. Безопасность полива и заряда | Не затрагивается |
| III. Проверяемость тестами | Да, это содержание вехи |
| IV. Контракт данных | Да. Формат вывода L476 закрепляется тестом без изменений |
| V. Возврат в сон | Сна в L476 пока нет. `HAL_MAX_DELAY` и `HAL_Delay` в текущем коде остаются до FW-1-3: это существующий долг, M0 новых не добавляет |
| VI. Секреты | Да. Пароль БД убирается из репозитория |
| VII. Малые изменения | Да. Отдельная ветка на каждую задачу плана |

Нарушений, требующих обоснования, нет.

## Project Structure

### Documentation (this feature)

```text
specs/001-m0-foundation/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/checks.md
├── checklists/requirements.md
└── tasks.md
```

### Source Code (repository root)

```text
.github/workflows/
├── ci.yml                    # новый: PR и push в develop
├── backend-checks.yml        # новый: вызывается из ci и backend-deploy
├── frontend-checks.yml       # новый: вызывается из ci и frontend-deploy
├── esp32-build.yml           # + вызов из ci
├── backend-deploy.yml        # + ожидание проверок
└── frontend-deploy.yml       # + ожидание проверок
STM-L476-FreeRTOS/STM_Garden_V2/
├── CMakeLists.txt, CMakePresets.json, cmake/   # новые, состав зависит от D1
├── BUILD.md                  # новый
├── Core/App/payload.{c,h}    # новый: сборка JSON без HAL
├── Core/App/fatal.{c,h}      # новый: коды ошибок на LD2
├── Core/Src/freertos.c       # вызовы модулей, хуки
└── tests/                    # новый: хост-тесты CTest
garden-backend/
├── pom.xml
├── src/main/java/com/example/garden/config/MqttConfig.java   # выключатель mqtt.enabled
├── src/main/resources/application.properties
├── src/main/resources/db/migration/V1__baseline.sql          # новый
└── src/test/                 # новый
garden-frontend/
├── package.json, eslint.config.js
└── src/utils/*.test.js, src/constants/thresholds.test.js     # новые
docker-compose.yml, .env.example
docs/db-migration.md          # новый: процедура для Алекса
```

**Structure Decision**: структура монорепозитория сохраняется, тесты лежат рядом со своим компонентом.

## Ключевые решения

1. **CI**. `ci.yml` определяет затронутые компоненты и запускает только их. Изменение workflow запускает все. Итоговая проверка `ci` падает, если упала любая нужная. Контракт — [contracts/checks.md](contracts/checks.md).
2. **Деплой**. Сборка образа получает `needs: checks`. Остальные шаги деплоя не меняются.
3. **L476**. Базовый список предупреждений пуст, поэтому CI считает любое новое предупреждение ошибкой. Локально это предупреждение, чтобы не мешать работе.
4. **Фатальные ошибки**. При запрещённых прерываниях LD2 мигает кодом: 2 — стек, 3 — память, 4 — `configASSERT`. Параметры FreeRTOS (проверка стека, хук памяти, куча 32 КБ) включает Алекс в CubeMX.
5. **MQTT в тестах**. Подключение к брокеру выключается свойством `mqtt.enabled=false`; по умолчанию оно включено, на сервере ничего не меняется.
6. **Миграции**. Схема и проверки — [data-model.md](data-model.md). `V1` сверяется с выгрузкой структуры рабочей БД.

## Порядок выкатки на сервер (выполняет Алекс, вне автоматики)

1. Бэкап БД и проверка перехода на копии по `docs/db-migration.md`.
2. Создать `.env` с `DB_PASSWORD` на сервере, сначала с текущим паролем.
3. Обычный деплой новой версии, проверка входа и истории измерений.
4. Отдельно сменить пароль: `ALTER USER`, `.env`, перезапуск backend.

До шагов 1–2 нельзя сливать изменения БД в `main` и вручную запускать Backend Deploy из `develop`.

## Риски

| Риск | Что делаем |
|---|---|
| Структура рабочей БД отличается от сущностей | Сверка с выгрузкой Алекса; backend не стартует при расхождении, откат — прежний образ |
| `.env` не создан до деплоя | Compose останавливается с сообщением, прежние контейнеры работают |
| Регенерация CubeMX ломает сборку | Каталоги подхватываются целиком; проверка входит в задачи |
| Вынос JSON меняет вывод L476 | Эталонный тест строки до и после |
| Линтер находит старые ошибки | Исправляются только без изменения поведения, остальные перечисляются |
