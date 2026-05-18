# Architecture Plan: Task Planner Firebase

## Общие принципы
Проект спроектирован по принципам Clean Architecture + MVVM, используя современный стек Android-разработки: Kotlin, Jetpack Compose, Coroutines + Flow, Room, Retrofit, Firebase. Соблюдается Принцип единственной ответственности (SRP).

## Структура пакетов
Проект разделен на слои в соответствии с Clean Architecture:

1. **`domain` (Бизнес-логика)**
   - Чистый Kotlin, не зависит от Android-фреймворка.
   - `models`: Доменные модели (`Task`, `UserProfile`).
   - `repositories`: Интерфейсы репозиториев (`TaskRepository`, `UserRepository`, `CrashReporter`).
   - `usecases`: Интеракторы (`GetTasksUseCase`, `AddTaskUseCase`, `UpdateTaskUseCase`).

2. **`data` (Данные)**
   - Зависит от `domain`. Реализует интерфейсы репозиториев.
   - `local`: Room Database, DAO (`TaskDao`), Entities.
   - `remote`: Retrofit API, Firebase (Firestore, Crashlytics), DTO.
   - `mappers`: Функции-расширения для маппинга DTO и Entities в Domain модели.
   - `repositories`: Реализации `TaskRepositoryImpl`, `UserRepositoryImpl`, `CrashReporterImpl`.

3. **`presentation` / `ui` (Интерфейс и состояние)**
   - `viewmodels`: Управление состоянием через `StateFlow`. Без ссылок на `Context` или UI-элементы.
   - `screens`: Composable-функции экранов.
   - `theme`: MaterialTheme, Typography, Colors. Никаких захардкоженных hex-цветов.
   - `navigation`: Навигационные графы.

## Схемы данных

### Room Entities (Local)
- **`TaskEntity`**:
  - `id: String` (Primary Key)
  - `title: String`
  - `description: String`
  - `isCompleted: Boolean`
  - `createdAt: Long`

### API DTOs (Remote)
- **`TaskDto`**:
  - `id: String?`
  - `title: String?`
  - `description: String?`
  - `completed: Boolean?`
  - `timestamp: Long?`
- **`UserDto`**:
  - `uid: String`
  - `email: String`
  - `fcmToken: String?`

## Обработка ошибок
Взаимодействие слоя `Data` и `Presentation` происходит с использованием структуры `Result<T>` для контролируемого возврата ошибок. Внутри приложения исключения не игнорируются, а перехватываются, логируются и отправляются в Crashlytics/AppMetrica.

## Список экранов и навигация
Навигация управляется через Jetpack Navigation Compose.

1. **`AuthScreen`** (Экран авторизации): Вход и регистрация пользователя.
2. **`TaskListScreen`** (Главный экран): Список задач.
3. **`TaskDetailScreen`** (Экран задачи): Создание или редактирование задачи.
4. **`ProfileScreen`** (Профиль): Информация о пользователе и настройки. Здесь же находится кнопка для тестового краша приложения в целях проверки аналитики.
5. **`AboutScreen`** (О приложении): Информация о разработчиках и версиях.

**Маршруты навигации:**
`Auth` -> `TaskList` <-> `TaskDetail`
`TaskList` -> `Profile`
`TaskList` -> `About`
