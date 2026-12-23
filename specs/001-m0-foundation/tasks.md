# Tasks: M0 — Фундамент: сборка, CI, тесты

**Input**: Design documents from `/specs/001-m0-foundation/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/checks.md

**Tests**: включены, их требуют FR-009, FR-011, FR-012, FR-014, FR-016.

**Organization**: задачи сгруппированы по пользовательским историям. В скобках — ID из `docs/ROADMAP.md`; статус этих ID ведётся только в `docs/roadmap/*.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: можно делать параллельно (другие файлы, нет незавершённых зависимостей)
- **[Story]**: история из spec.md
- **Алекс:** — шаг выполняет Алекс, агент готовит инструкцию
- `L476/` = `STM-L476-FreeRTOS/STM_Garden_V2/`

---

## Phase 1: Setup

- [ ] T001 **Алекс:** закоммитить `.specify/`, `.claude/skills/` и `specs/` в ветке `feature/M0-spec-kit` и слить PR в `develop`
- [x] T002 [P] Добавить `**/build/` прошивки L476 и `.claude/settings.local.json` в `.gitignore`

---

## Phase 2: Foundational

Общих блокирующих задач нет: компоненты независимы, каждая история начинается сразу после Phase 1.

---

## Phase 3: User Story 1 — Проверка каждого изменения до merge (P1) 🎯 MVP

**Goal**: PR показывает результат по каждому компоненту, деплой ждёт проверок (OPS-0-1).

**Independent Test**: quickstart, проверки 4–6.

- [x] T003 [P] [US1] Создать `.github/workflows/backend-checks.yml` (`workflow_call`, JDK 21, `./mvnw verify`, права только на чтение)
- [x] T004 [P] [US1] Создать `.github/workflows/frontend-checks.yml` (`workflow_call`, Node 20, `npm ci`, `npm run build`; `lint` и `test` добавит T029)
- [x] T005 [P] [US1] Добавить `workflow_call` в `.github/workflows/esp32-build.yml`, поведение на push в `main` сохранить
- [x] T006 [US1] Создать `.github/workflows/ci.yml`: выбор затронутых компонентов через `git diff`, вызов T003–T005, итоговая проверка `ci` по `contracts/checks.md`
- [x] T007 [P] [US1] Добавить `needs` на `backend-checks.yml` в `.github/workflows/backend-deploy.yml`, шаги деплоя не менять
- [x] T008 [P] [US1] Добавить `needs` на `frontend-checks.yml` в `.github/workflows/frontend-deploy.yml`, шаги деплоя не менять
- [x] T009 [US1] Проверить все файлы `.github/workflows/*.yml` через actionlint
- [ ] T010 [US1] **Алекс:** открыть PR, затем пробные PR по `quickstart.md` (ошибка в компоненте, только документация); агент разбирает результаты
- [ ] T011 [US1] **Алекс:** включить защиту веток `develop` и `main` с обязательной проверкой `ci` по инструкции агента в `docs/DEVELOPMENT.md`

**Checkpoint**: красный PR нельзя слить, деплой запускается только после проверок.

---

## Phase 4: User Story 2 — Сборка прошивки L476 без IDE (P1)

**Goal**: одна команда даёт прошивку из чистой копии (FW-0-1).

**Independent Test**: quickstart, проверки 1–2.

**Сначала решение D1** (T047–T049; номера добавлены позже, выполняются первыми). T012–T016 описывают вариант 1 и уточняются после выбора.

- [ ] T047 [US2] Подготовить отдельную копию проекта для VS Code вне рабочего каталога `L476/`, с настройкой отладки и окном FreeRTOS, и инструкцию проверки
- [ ] T048 [US2] **Алекс:** проверить на плате отладку копии в VS Code: прошивка, точки останова, переменные, регистры, задачи FreeRTOS
- [ ] T049 [US2] **Алекс:** выбрать способ сборки; агент записывает решение в `research.md` (D1) и `docs/roadmap/firmware.md` (FW-0-1) и уточняет T012–T016
- [ ] T012 [P] [US2] Создать `L476/cmake/arm-none-eabi.cmake`: Cortex-M4, `fpv4-sp-d16`, hard float, поиск GCC в `PATH` или по переменной
- [ ] T013 [US2] Создать `L476/CMakeLists.txt` и `L476/CMakePresets.json`: `.elf`, `.bin`, `.hex`, отчёт о памяти, опция «предупреждение = ошибка»
- [ ] T014 [US2] Собрать из чистого клона GCC 13.3 и написать `L476/BUILD.md`: установка, команды, базовый список предупреждений (сейчас пустой)
- [ ] T015 [US2] Добавить job `firmware-l476` в `.github/workflows/ci.yml` с GCC 13.3.Rel1, action закрепить по SHA, прошивку сохранить как artifact
- [ ] T016 [US2] **Алекс:** собрать проект в STM32CubeIDE, перегенерировать код из `L476/STM_Garden_V2.ioc` и собрать снова; агент проверяет diff и сборку CMake

**Checkpoint**: прошивка собирается в IDE, из командной строки и в CI.

---

## Phase 5: User Story 3 — Тесты логики на всех уровнях (P2)

**Goal**: логика проверяется без платы, сервера и брокера (BE-0-1, FE-0-1, FW-0-3).

**Independent Test**: quickstart, проверка 3; намеренная поломка логики роняет тест.

### Backend (BE-0-1)

- [ ] T017 [US3] Добавить тестовые зависимости и `testcontainers.version` 1.21.4 в `garden-backend/pom.xml`
- [ ] T018 [US3] Добавить свойство `mqtt.enabled` (по умолчанию `true`) для входящего адаптера в `garden-backend/src/main/java/com/example/garden/config/MqttConfig.java`
- [ ] T019 [US3] Создать базу тестов: `garden-backend/src/test/java/com/example/garden/TestDatabase.java` (PostgreSQL 16) и `garden-backend/src/test/resources/application-test.properties` (`mqtt.enabled=false`)
- [ ] T020 [P] [US3] Тест запуска контекста в `garden-backend/src/test/java/com/example/garden/GardenBackendApplicationTests.java`
- [ ] T021 [P] [US3] Тесты анонимного доступа, CSRF и роли ADMIN в `garden-backend/src/test/java/com/example/garden/config/SecurityConfigTest.java`
- [ ] T022 [P] [US3] Тесты видимости: владелец, чужой пользователь, ADMIN, неизвестный датчик в `garden-backend/src/test/java/com/example/garden/service/SensorAccessServiceTest.java`

### Frontend (FE-0-1)

- [ ] T023 [US3] Добавить зависимости и скрипты `lint` и `test` в `garden-frontend/package.json` и `garden-frontend/package-lock.json`
- [ ] T024 [US3] Создать `garden-frontend/eslint.config.js`; ошибки исправить без изменения поведения, остальные перечислить в отчёте
- [ ] T025 [P] [US3] Тесты `toDate`, `latestByType`, `aggregateSeries` с фиксированным временем и зоной в `garden-frontend/src/utils/sensorData.test.js`
- [ ] T026 [P] [US3] Тесты границ `getStatus` в `garden-frontend/src/constants/thresholds.test.js`

### Прошивка (FW-0-3, после US2)

- [ ] T027 [US3] Создать проект `L476/tests/` (`CMakeLists.txt`, `CMakePresets.json`, `check.h`) и `L476/tests/test_payload.c` с эталонной строкой текущего JSON на 8 каналов, ошибкой канала и нехваткой буфера
- [ ] T028 [US3] Вынести `appendf` и сборку JSON из `L476/Core/Src/freertos.c` в `L476/Core/App/payload.c` и `payload.h` без HAL; формат вывода не менять

### CI

- [ ] T029 [US3] Добавить `lint` и `test` в `.github/workflows/frontend-checks.yml`, хост-тесты в job `firmware-l476` в `.github/workflows/ci.yml`

**Checkpoint**: тесты трёх компонентов зелёные локально и в CI.

---

## Phase 6: User Story 4 — Видимые фатальные ошибки прошивки (P2)

**Goal**: плата показывает причину остановки на LD2 (FW-0-2).

**Independent Test**: quickstart, проверки 9–10.

- [ ] T030 [US4] **Алекс:** в CubeMX (`L476/STM_Garden_V2.ioc`) включить проверку стека (вариант 2) и хук нехватки памяти, поставить кучу 32768 байт, перегенерировать; агент даёт точные шаги и проверяет diff
- [ ] T031 [US4] Создать `L476/Core/App/fatal.c` и `fatal.h`: запрет прерываний, коды LD2 2, 3, 4 по `contracts/checks.md`
- [ ] T032 [US4] Вызвать `fatal` из хуков в `L476/Core/Src/freertos.c` и из `configASSERT` в `L476/Core/Inc/FreeRTOSConfig.h`, только внутри `USER CODE`
- [ ] T033 [US4] Добавить в `L476/CMakeLists.txt` тестовые опции «переполнить стек» и «исчерпать память», по умолчанию выключенные; описать проверку в `L476/BUILD.md`
- [ ] T034 [US4] **Алекс:** проверить на плате коды 2 и 3, затем обычную прошивку: JSON раз в секунду в прежнем формате

**Checkpoint**: FW-0-2 закрывается после подтверждения Алекса.

---

## Phase 7: User Story 5 — Управляемая схема БД и пароль вне репозитория (P3)

**Goal**: изменения БД воспроизводимы, пароля в git нет (BE-0-2, OPS-1-1). Нужны T017–T019.

**Independent Test**: quickstart, проверки 7–8.

- [ ] T035 [US5] **Алекс:** выгрузить структуру рабочей БД (`pg_dump --schema-only`, без данных) по команде агента
- [ ] T036 [US5] Создать `garden-backend/src/test/resources/db/legacy-schema.sql` из выгрузки T035
- [ ] T037 [US5] Написать `garden-backend/src/test/java/com/example/garden/DatabaseMigrationTest.java`: четыре состояния из `data-model.md`, число строк до и после
- [ ] T038 [US5] Добавить Flyway в `garden-backend/pom.xml`, создать `garden-backend/src/main/resources/db/migration/V1__baseline.sql` по `data-model.md`, включить baseline и `ddl-auto=validate` в `garden-backend/src/main/resources/application.properties`
- [ ] T039 [P] [US5] Заменить пароль БД на обязательную `${DB_PASSWORD:?}` в `docker-compose.yml` (backend и db), обновить `.env.example`
- [ ] T040 [US5] Добавить job `compose` в `.github/workflows/ci.yml` по `contracts/checks.md`
- [ ] T041 [US5] Написать `docs/db-migration.md`: бэкап, проверка на копии с подсчётом строк, `.env` на сервере, деплой, смена пароля, откат, запрет ручного Backend Deploy из `develop` до перехода
- [ ] T042 [US5] **Алекс:** проверить переход на копии рабочей БД по `docs/db-migration.md`

**Checkpoint**: можно сливать в `develop`. Рабочий сервер Алекс переводит отдельно.

---

## Phase 8: Polish

- [ ] T043 [P] Обновить команды и описание CI в `CLAUDE.md`, `README.md`, `docs/DEVELOPMENT.md`
- [ ] T044 [P] Записать отдельную задачу про 6 уязвимостей `npm audit` в «Задачи, найденные при работе» в `docs/roadmap/frontend.md`
- [ ] T045 Пройти все проверки `quickstart.md` и записать результаты с датой
- [ ] T046 Обновить статусы и заметки 8 задач в `docs/roadmap/*.md`; веху в `docs/ROADMAP.md` закрывает Алекс

---

## Dependencies & Execution Order

- Phase 1 → US1 и US2. T047 → T048 → T049 → T012–T016. T015 требует T006.
- US3: backend и frontend — после Phase 1; прошивка (T027–T028) — после T013; T029 — после T006, T015, T024–T028.
- US4 — после T016 и T028 (общий `freertos.c`).
- US5 — после T019; T037 → T038 (сначала падающий тест); T040 — после T006 и T039.
- Polish — после всех историй.

`ci.yml` меняют T006, T015, T029, T040: только по очереди.

### Ветки и PR

| PR | Задачи |
|---|---|
| `feature/M0-spec-kit` | T001–T002 |
| `feature/OPS-0-1-ci` | T003–T011 |
| `feature/FW-0-1-headless-build` | T047–T049, T012–T016 |
| `feature/BE-0-1-tests` | T017–T022 |
| `feature/FE-0-1-lint-tests` | T023–T026, T044, часть T029 |
| `feature/FW-0-3-host-tests` | T027–T028, часть T029 |
| `feature/FW-0-2-freertos-diagnostics` | T030–T034 |
| `feature/BE-0-2-flyway` | T035–T038, T041–T042 |
| `feature/OPS-1-1-db-password` | T039–T040, часть T041 |
| `feature/M0-docs` | T043, T045–T046 |

### Parallel Opportunities

- US1: T003, T004, T005 — разные файлы.
- После Phase 1: US1, US2, backend и frontend из US3 не зависят друг от друга.
- US3: T020–T022 после T019; T025–T026 после T023.

---

## Implementation Strategy

1. **MVP**: Phase 1 и US1. С этого момента каждый следующий PR проверяется автоматически.
2. US2, затем US3: тесты добавляются в уже работающий CI.
3. US4 и US5 — когда у Алекса есть плата и доступ к БД; они не блокируют друг друга.
4. После каждого PR — остановка на проверку и merge Алексом.
