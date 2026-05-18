# Лабораторная работа №8: Крашлитика (Firebase Crashlytics, Sentry, Yandex AppMetrica)

Данный проект представляет собой Android-приложение (планировщик задач Task Planner) на базе Kotlin и Jetpack Compose, в которое интегрированы современные системы аналитики и отслеживания падений (crash reporting). Проект реализован в рамках учебного курса по мобильной разработке.

## Цель работы
Освоить сбор и анализ runtime-ошибок в Android-приложении. Научиться читать stacktrace, подключать сервисы аналитики, передавать в отчет контекст пользовательской сессии (логирование, пользовательские ключи, идентификаторы) и корректно работать с релизными сборками (включая R8/ProGuard и загрузку mapping-файлов).

## Стек технологий
* **Язык**: Kotlin
* **UI**: Jetpack Compose
* **Архитектура**: Clean Architecture + MVVM (Model-View-ViewModel)
* **Асинхронность**: Kotlin Coroutines + Flow
* **Инструменты аналитики и крашлитики**:
  * Firebase Crashlytics & Analytics
  * Yandex AppMetrica
  * Sentry (опционально/в качестве альтернативного провайдера)

## Что реализовано в рамках ЛР 8

1. **Интеграция SDK**:
   * В проект успешно интегрированы и настроены зависимости для **Firebase Crashlytics** и **Yandex AppMetrica**.
   * Настроен плагин Google Services для связи с консолью Firebase.

2. **Архитектурный фасад (CrashReporter)**:
   * Для предотвращения жесткой зависимости от сторонних библиотек разработан интерфейс `CrashReporter`:
     ```kotlin
     interface CrashReporter {
         fun log(message: String)
         fun setKey(key: String, value: String)
         fun setUserId(userId: String?)
         fun recordNonFatal(throwable: Throwable)
     }
     ```
   * Созданы конкретные реализации фасада: `FirebaseCrashReporter` и `AppMetricaCrashReporter`.

3. **Сбор контекста сессии и логирование**:
   * Настроена отправка некритичных исключений (non-fatal errors) с помощью `recordException` (Crashlytics) и `reportError` (AppMetrica).
   * Реализовано логирование действий пользователя (breadcrumbs / логирование переходов по экранам) перед возникновением ошибки без логирования чувствительных данных (паролей, токенов).
   * Добавлена передача пользовательских ключей (custom keys, например, `screen`, `auth_state`) и технического идентификатора пользователя (хеш-идентификатора) для фильтрации отчетов.

4. **Тестирование системы сбора ошибок**:
   * В интерфейс добавлена кнопка для имитации преднамеренного сбоя (выброс `NullPointerException` / `RuntimeException`).
   * Проверена работа автоматического сбора отчетов при фатальных падениях.

5. **Релизная оптимизация**:
   * Настроена оптимизация и обфускация кода с использованием R8/ProGuard (`isMinifyEnabled = true`, `isShrinkResources = true`).
   * В `proguard-rules.pro` добавлены правила для сохранения отладочной информации (`SourceFile`, `LineNumberTable`), необходимой для корректной деобфускации стектрейсов в консолях аналитики с помощью `mapping.txt`.
