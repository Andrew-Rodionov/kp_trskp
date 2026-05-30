## Стек

- **Backend:** Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, WebSocket + STOMP
- **Frontend:** HTML5, CSS3, vanilla JavaScript, fetch/AJAX
- **БД:** PostgreSQL

## Быстрый запуск

### Запуск сервера

```bash
mvn spring-boot:run
```

или для запуска без тестов:

```bash
mvn -DskipTests spring-boot:run
```

### Сборка и компиляция

```bash
mvn -DskipTests package
```

Если нужно только скомпилировать:

```bash
mvn -DskipTests compile
```

Очистка артефактов:

```bash
mvn clean
```

Сервер слушает **все интерфейсы** (`0.0.0.0:8080`) — доступен из LAN.

### Подключение клиентов

Откройте в браузере на любом устройстве в сети:

```
http://localhost:8080/login.html
http://192.168.1.1:8080/login.html
```

## Основные REST-эндпоинты

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/register` | Регистрация |
| POST | `/api/auth/login` | Вход |
| GET | `/api/users/search?q=` | Поиск пользователей |
| GET | `/api/users/me` | Мой профиль |
| POST | `/api/users/me/avatar` | Загрузка аватара (multipart) |
| POST | `/api/messages/chat/{id}/attachment` | Отправка файла в чат (multipart + опциональный текст) |
| GET | `/api/chats` | Список чатов |
| POST | `/api/chats` | Создание чата |
| GET | `/api/messages/chat/{id}` | История |
| POST | `/api/messages/chat/{id}` | Отправка |
| PUT | `/api/messages/{id}` | Редактирование |
| DELETE | `/api/messages/{id}` | Удаление |
| PATCH | `/api/messages/{id}/status?status=` | Статус (SENT/DELIVERED/READ) |
| POST | `/api/messages/chat/{id}/read` | Пометить чат прочитанным |
| GET | `/api/messages/chat/{id}/export` | Экспорт .txt |

## WebSocket

- Endpoint: `/ws` (SockJS + STOMP)
- Подключение с JWT: заголовок `Authorization: Bearer <token>`
- Отправка: `/app/chat/{chatId}/send`
- Подписка на сообщения: `/topic/chat/{chatId}`
- Подписка на статусы: `/topic/chat/{chatId}/status`

## Структура проекта

```text
src/main/java/com/kp/lanchat/
├── config/          WebSocket, CORS, MVC (uploads)
├── controller/      REST API
├── dto/             DTO для JSON
├── entity/          JPA-сущности
├── exception/       Обработка ошибок
├── repository/      Spring Data JPA
├── security/        JWT + WebSocket auth
├── service/         Бизнес-логика
└── websocket/       STOMP-контроллер

src/main/resources/
├── application.yml
├── db/schema.sql
└── static/          Frontend (HTML/CSS/JS)
```

## Реализованный функционал

- Регистрация и авторизация (BCrypt)
- Поиск пользователей по username / @tag
- Приватные и групповые чаты
- Real-time сообщения (WebSocket + STOMP)
- Эмодзи, редактирование, удаление сообщений
- Статусы: отправлено / доставлено / прочитано
- Аватары (загрузка и отображение)
- Поиск и фильтр по дате в чате
- Отправка файлов в чат и загрузка вложений
- Профиль пользователя (включая IP)
- Экспорт истории в .txt
- Тёмная адаптивная тема

## Сборка

```bash
mvn -DskipTests package
java -jar target/lan-chat-1.0.0.jar
```