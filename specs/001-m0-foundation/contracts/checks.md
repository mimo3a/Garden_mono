# Contract: проверки и команды

## Проверки в GitHub

Запуск: PR в `develop` и `main`, push в `develop`. Права: только чтение репозитория, без secrets.

| Проверка | Запускается при изменении | Что выполняет |
|---|---|---|
| `firmware-l476` | `STM-L476-FreeRTOS/**` | сборка, предупреждение = ошибка; хост-тесты |
| `esp32` | `ESP/**` | `pio run` с `secrets.h.example` |
| `backend` | `garden-backend/**` | `./mvnw verify` |
| `frontend` | `garden-frontend/**` | `npm ci`, `lint`, `test`, `build` |
| `compose` | `docker-compose.yml`, `.env.example` | `docker compose config` с паролем и без него |
| `ci` | всегда | успех, если каждая запущенная проверка успешна, а остальные пропущены |

- Изменение `.github/workflows/**` запускает все проверки.
- Обязательной в защите веток делается только `ci`.
- Деплой backend и frontend зависит от проверки своего компонента, в том числе при ручном запуске.

## Команды

| Компонент | Каталог | Команда |
|---|---|---|
| L476, сборка | `STM-L476-FreeRTOS/STM_Garden_V2` | `build.ps1` (Windows) или `cmake --preset Debug`, затем `cmake --build --preset Debug` |
| L476, хост-тесты | `STM-L476-FreeRTOS/STM_Garden_V2/tests` | `cmake --workflow --preset host` |
| ESP32 | `ESP` | `pio run` |
| Backend | `garden-backend` | `./mvnw verify` |
| Frontend | `garden-frontend` | `npm run lint`, `npm test`, `npm run build` |

## Коды LD2

| Миганий | Причина |
|---|---|
| 2 | переполнение стека |
| 3 | нехватка памяти FreeRTOS |
| 4 | `configASSERT` |

Серия повторяется с паузой, прерывания запрещены, плата ждёт сброса.
