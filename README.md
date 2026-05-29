# Салон красоты — клиент-серверное мобильное приложение

Курсовой проект по дисциплине «Разработка клиент-серверных мобильных приложений».

## Функции

- **Регистрация и авторизация** (телефон + пароль)
- **Поиск услуг** с историей (до 10), очисткой, ProgressBar, плейсхолдерами
- **Тёмная тема** (переключатель в шапке)
- **Запись**: услуга → мастер → дата/время
- **Мои записи** и отмена

## Стек

| Часть | Технологии |
|-------|------------|
| Клиент | Kotlin, Jetpack Compose, MVVM, Retrofit |
| Сервер | Kotlin, Ktor 3, Exposed, H2 |

## Запуск

### 1. Сервер

```bash
./gradlew :server:run
```

Или в IntelliJ IDEA: конфигурация **Salon Server (Ktor)**.

Проверка: `http://localhost:8080/api/services`

### 2. Приложение

Android Studio → Run на эмуляторе.  
URL сервера: `http://10.0.2.2:8080/` (эмулятор).  
На реальном устройстве измените `BASE_URL` в `app/build.gradle.kts`.

### 3. Тесты

```bash
./gradlew :app:testDebugUnitTest :server:test
```

Сценарии ручного тестирования: [TEST_SCENARIOS.md](TEST_SCENARIOS.md)

## API

| Метод | Endpoint |
|-------|----------|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |
| GET | `/api/services` |
| GET | `/api/services/search?q=` |
| GET | `/api/masters?serviceId=` |
| GET | `/api/slots?masterId=&serviceId=&date=` |
| POST | `/api/appointments` |
| GET | `/api/appointments?phone=` |
| DELETE | `/api/appointments/{id}` |
