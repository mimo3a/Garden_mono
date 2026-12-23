# Сборка и отладка прошивки L476

Код пишется, собирается и отлаживается в VS Code. CubeMX нужен для пинов и периферии (`STM_Garden_V2.ioc`) и создаёт файлы CMake.

## Установка

1. VS Code и расширение **STM32Cube for Visual Studio Code** (`stmicroelectronics.stm32-vscode-extension`). VS Code предложит его при открытии папки. Оно ставит GCC 13.3, CMake, Ninja и отладчик в `%LOCALAPPDATA%\stm32cube\bundles`.
2. STM32CubeMX 6.16.

GCC 10 из Chocolatey прошивку не собирает (ошибка в `.ld`, секция `.ARM.extab`). `build.ps1` ставит инструменты ST первыми в `PATH`.

## Работа в VS Code

Откройте в VS Code именно эту папку (`STM-L476-FreeRTOS/STM_Garden_V2`).

- `Ctrl+Shift+B`: сборка.
- `F5`: сборка, **запись прошивки на плату**, остановка в `main`.

Подчёркивания в редакторе появляются до первой сборки: подсказки берут настройки из `build/Debug`. После сборки выполните **Developer: Reload Window**.

## Сборка из командной строки

Windows, из этой папки:

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

Вариант с оптимизацией: добавить `-Preset Release`.

Другая система, если GCC 13.3, CMake (3.24+) и Ninja есть в `PATH`:

```bash
cmake --preset Debug
cmake --build --preset Debug
```

Результат: `build/<вариант>/STM_Garden_V2.elf`, `.bin`, `.hex`.

## Новый файл `.c`

Добавьте его в `CMakeLists.txt`, в раздел `Add user sources here` (сейчас там файлы `Core/MyLib`). Файлы, созданные CubeMX, он добавляет сам в `cmake/stm32cubemx/CMakeLists.txt`; этот файл вручную не менять.

## Генерация в CubeMX

1. Сохраните изменения в git.
2. Измените `.ioc`, нажмите **Generate Code**. Toolchain должен оставаться **CMake**.
3. Соберите проект и посмотрите diff. Изменения только в окончаниях строк `Drivers/` в git не попадают.

`CMakeLists.txt` и код в `USER CODE` CubeMX сохраняет (проверено 2026-12-23, CubeMX 6.16).

## Предупреждения

Базовый список пуст: 0 предупреждений с `-Wall` (GCC 13.3.1, 2026-12-23). В GitHub любое предупреждение компилятора считается ошибкой.

Размер Debug: Flash 36 816 Б, RAM 15 088 Б.

## STM32CubeIDE

Файлы проекта CubeIDE (`.project`, `.cproject`) остались, но CubeMX их больше не обновляет. Новые файлы и настройки в них сами не появятся.
