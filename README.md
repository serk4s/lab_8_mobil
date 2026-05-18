# Лабораторная работа 7

Тема: **Task Planner Firebase**. Это отдельное Android-приложение, продолжающее проект из лабораторной работы 6.

## Реализовано

- Подключены Google Services plugin, Firebase BoM, Analytics, Cloud Messaging, Remote Config и Firestore.
- `PushMessagingService` наследует `FirebaseMessagingService`, обрабатывает `onNewToken()` и `onMessageReceived()`.
- FCM-токен сохраняется в `SharedPreferences`, логируется и обновляется в Firestore для текущего пользователя.
- Уведомления создают `NotificationChannel`, используют `NotificationCompat` и открывают `MainActivity` с данными из `data`-блока.
- Для Android 13+ реализован runtime-запрос `POST_NOTIFICATIONS`.
- `RemoteConfigService` скрывает Firebase Remote Config; значения по умолчанию лежат в `app/src/main/res/xml/remote_config_defaults.xml`.
- `FirebaseProfileService` сохраняет профиль пользователя в коллекцию `users`, обновляет FCM-токен и читает профиль через `addSnapshotListener()`.
- `firestore.rules` содержит правило `request.auth.uid == userId` для консоли Firebase.

## Firebase

В `app/google-services.json` лежит demo-файл, чтобы проект собирался без личного Firebase-проекта. Для реальной проверки замените его файлом из Firebase Console для `applicationId = edu.lab7.taskplanner`.

Для стабильной сборки Firebase-зависимостей в `gradle.properties` увеличена память Gradle daemon.
