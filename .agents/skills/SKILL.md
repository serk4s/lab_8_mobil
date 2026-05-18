### 1. Файл `.agent/skills/gradle-validator/SKILL.md`

```markdown
# Skill: Android Project Gradle Validator & Self-Healing

## Metadata
- **Name:** gradle-validator
- **Version:** 1.0.0
- **Description:** Скилл для автоматической проверки компиляции Android-проекта, валидации зависимостей в Version Catalogs и исправления ошибок сборки (Self-Healing).
- **Platform:** Android (Gradle/Kotlin DSL)

## Intent Matching (Триггеры для LLM)
Агент должен активировать этот скилл, если пользователь запрашивает:
- Проверку сборки проекта ("проверь сборку", "скомпилируй", "проверь ошибки").
- После изменения файлов `build.gradle.kts`, `libs.versions.toml` или `AndroidManifest.xml`.
- После генерации новых UI-экранов, ViewModels или архитектурных слоев (Data/Domain).

## Prerequisites
- Установленный JDK (совместимый с версией Gradle в проекте).
- Наличие исполняемого файла `./gradlew` в корневом каталоге проекта.

## Execution Steps (Алгоритм выполнения)

### Шаг 1: Предварительная проверка конфигурации
Перед запуском компиляции проверь наличие файла `gradle/libs.versions.toml`. Если файл изменен, убедись, что синтаксис TOML не нарушен (все блоки `[versions]`, `[libraries]`, `[plugins]` закрыты корректно).

### Шаг 2: Запуск сборки
Выполни команду сборки отладочной версии приложения в терминале проекта:
```bash
./gradlew assembleDebug --no-daemon

```

### Шаг 3: Анализ результатов сборки

Прочитай вывод терминала (`stdout` и `stderr`):

* **Сценарий А: Сборка успешна (BUILD SUCCESSFUL)**
Заверши выполнение скилла. Сообщи пользователю: "Проект успешно скомпилирован. Ошибок сборки не обнаружено."
* **Сценарий Б: Сборка упала (BUILD FAILED)**
Переходи к Шагу 4 (Цикл самоисправления).

### Шаг 4: Цикл самоисправления (Self-Healing Loop)

Максимальное количество итераций цикла: 3.

1. **Парсинг лога ошибки:** Найди ключевые маркеры ошибок в логе:
* `Unresolved reference: [X]` -> Пропущена зависимость или не добавлен `import`. Проверь `libs.versions.toml` и блок `dependencies` в `build.gradle.kts`.
* `Type mismatch: inferred type is X but Y was expected` -> Ошибка типизации в Kotlin-коде. Исправь сигнатуру функции или приведение типов.
* `Configuration with name 'X' not found` -> Ошибка в Gradle-скрипте (например, использование `implementation` вместо `api` в неверном контексте).
* `Duplicate class found` -> Конфликт зависимостей. Используй `./gradlew dependencyInsight` для поиска дубликатов.


2. **Внесение исправлений:** Автономно исправь целевой файл, вызвавший ошибку сборки.
3. **Повторный запуск:** Снова запусти `./gradlew assembleDebug --no-daemon`.
4. **Проверка лимита:** Если после 3 попыток сборка всё еще падает, прерви цикл, выведи пользователю чистый Stack Trace ошибки и предложи варианты ручного исправления.

```

---

### 2. Файл `.agent/skills/adb-logger/SKILL.md`

```markdown
# Skill: ADB Runtime Logger & Crash Analyzer

## Metadata
- **Name:** adb-logger
- **Version:** 1.0.0
- **Description:** Скилл для взаимодействия с Android Debug Bridge (ADB). Используется для чтения логов рантайма (logcat), поиска причин падения приложения (Crash/ANR) и проверки состояния эмулятора.
- **Platform:** Android OS / Android Emulator

## Intent Matching (Триггеры для LLM)
Агент должен активировать этот скилл, если пользователь сообщает о проблемах во время работы приложения:
- "Приложение вылетает при нажатии кнопки"
- "Лог застыл / белый экран"
- "Не приходят данные с сервера"
- "Посмотри, что в логкате"

## Prerequisites
- Утилита `adb` должна быть доступна в переменной окружения PATH (обычно находится в `~/Library/Android/sdk/platform-tools/` на macOS или `AppData\Local\Android\Sdk\platform-tools\` на Windows).

## Execution Steps (Алгоритм выполнения)

### Шаг 1: Проверка доступных устройств
Выполни команду для поиска активных эмуляторов или физических устройств:
```bash
adb devices

```

* **Анализ вывода:**
* Если список пуст (`List of devices attached` и дальше пусто), останови выполнение и выведи сообщение: "Активные Android-устройства или эмуляторы не найдены. Пожалуйста, запустите эмулятор в Android Studio."
* Если устройств несколько, выбери девайс со статусом `device` и используй флаг `-s [имя_устройства]` в последующих командах.



### Шаг 2: Поиск критических ошибок (Crash Dump)

Чтобы не читать весь массив логов, отфильтруй вывод по критическим системным сбоям AndroidRuntime:

```bash
adb logcat -d *:E | grep "AndroidRuntime" -A 15

```

*(Если используется ОС Windows без bash, используй эквивалент с `findstr`: `adb logcat -d *:E | findstr /R "AndroidRuntime"`)*

### Шаг 3: Локализация ошибки в коде проекта

1. Проанализируй полученный Stack Trace.
2. Найди строку, указывающую на индентификатор твоего пакета приложения (например, `at com.example.myapp.presentation.main.MainViewModel.loadData(MainViewModel.kt:42)`).
3. Определи тип рантайм-исключения:
* `NullPointerException` (обращение к null-объекту).
* `IllegalArgumentException` / `IllegalStateException` (неверное состояние компонента).
* `NetworkOnMainThreadException` (сетевой запрос выполняется в главном UI-потоке вместо Dispatchers.IO).
* `Compose Runtime Exceptions` (ошибка рекомпозиции или бесконечный цикл состояний).



### Шаг 4: Генерация патча

1. Открой файл и строку, где произошел сбой.
2. Сгенерируй безопасный код (добавь блоки `try-catch`, проверку на null оператором `?.let {}`, переключи контекст корутины через `withContext(Dispatchers.IO)` для сети).
3. Передай управление скиллу `gradle-validator` для сборки исправленной версии.

```

```