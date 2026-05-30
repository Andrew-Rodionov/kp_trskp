# Полная техническая документация проекта LAN Web Chat

## Оглавление

1. `pom.xml`
2. `README.md`
3. `src/main/resources/application.yml`
4. `src/main/resources/db/schema.sql`
5. `src/main/resources/static/index.html`
6. `src/main/resources/static/login.html`
7. `src/main/resources/static/register.html`
8. `src/main/resources/static/css/styles.css`
9. `src/main/resources/static/js/api.js`
10. `src/main/resources/static/js/auth.js`
11. `src/main/resources/static/js/chat.js`
12. `src/main/resources/static/js/websocket.js`
13. `src/main/java/com/kp/lanchat/LanChatApplication.java`
14. `src/main/java/com/kp/lanchat/config/CorsConfig.java`
15. `src/main/java/com/kp/lanchat/config/WebMvcConfig.java`
16. `src/main/java/com/kp/lanchat/config/WebSocketConfig.java`
17. `src/main/java/com/kp/lanchat/controller/AuthController.java`
18. `src/main/java/com/kp/lanchat/controller/ChatController.java`
19. `src/main/java/com/kp/lanchat/controller/MessageController.java`
20. `src/main/java/com/kp/lanchat/controller/UserController.java`
21. `src/main/java/com/kp/lanchat/dto/auth/RegisterRequest.java`
22. `src/main/java/com/kp/lanchat/dto/auth/LoginRequest.java`
23. `src/main/java/com/kp/lanchat/dto/auth/AuthResponse.java`
24. `src/main/java/com/kp/lanchat/dto/chat/CreateChatRequest.java`
25. `src/main/java/com/kp/lanchat/dto/chat/ChatResponse.java`
26. `src/main/java/com/kp/lanchat/dto/chat/ChatMemberInfoResponse.java`
27. `src/main/java/com/kp/lanchat/dto/message/MessageRequest.java`
28. `src/main/java/com/kp/lanchat/dto/message/MessageResponse.java`
29. `src/main/java/com/kp/lanchat/dto/message/MessageStatusEvent.java`
30. `src/main/java/com/kp/lanchat/dto/user/UserResponse.java`
31. `src/main/java/com/kp/lanchat/entity/Users.java`
32. `src/main/java/com/kp/lanchat/entity/Chat.java`
33. `src/main/java/com/kp/lanchat/entity/ChatMember.java`
34. `src/main/java/com/kp/lanchat/entity/Message.java`
35. `src/main/java/com/kp/lanchat/entity/enums/ChatType.java`
36. `src/main/java/com/kp/lanchat/entity/enums/MessageStatus.java`
37. `src/main/java/com/kp/lanchat/exception/GlobalExceptionHandler.java`
38. `src/main/java/com/kp/lanchat/repository/UsersRepository.java`
39. `src/main/java/com/kp/lanchat/repository/ChatRepository.java`
40. `src/main/java/com/kp/lanchat/repository/ChatMemberRepository.java`
41. `src/main/java/com/kp/lanchat/repository/MessageRepository.java`
42. `src/main/java/com/kp/lanchat/security/CustomUserDetailsService.java`
43. `src/main/java/com/kp/lanchat/security/JwtAuthFilter.java`
44. `src/main/java/com/kp/lanchat/security/JwtService.java`
45. `src/main/java/com/kp/lanchat/security/SecurityConfig.java`
46. `src/main/java/com/kp/lanchat/security/WebSocketAuthInterceptor.java`
47. `src/main/java/com/kp/lanchat/service/AuthService.java`
48. `src/main/java/com/kp/lanchat/service/ChatService.java`
49. `src/main/java/com/kp/lanchat/service/FileStorageService.java`
50. `src/main/java/com/kp/lanchat/service/MessageService.java`
51. `src/main/java/com/kp/lanchat/service/UserService.java`
52. `src/main/java/com/kp/lanchat/service/WebSocketNotificationService.java`
53. `src/main/java/com/kp/lanchat/service/impl/AuthServiceImpl.java`
54. `src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java`
55. `src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java`
56. `src/main/java/com/kp/lanchat/service/impl/UserServiceImpl.java`
57. `src/main/java/com/kp/lanchat/websocket/ChatWebSocketController.java`

---

# Пошаговая инструкция: от входа до отправки сообщения и вложения

1. Вход в систему (окно входа)
   - Откройте [src/main/resources/static/login.html](src/main/resources/static/login.html)
   - Клиентская логика: [src/main/resources/static/js/auth.js](src/main/resources/static/js/auth.js)
   - Бэкенд: контроллер [src/main/java/com/kp/lanchat/controller/AuthController.java](src/main/java/com/kp/lanchat/controller/AuthController.java) -> сервис [src/main/java/com/kp/lanchat/service/AuthService.java](src/main/java/com/kp/lanchat/service/AuthService.java) -> реализация [src/main/java/com/kp/lanchat/service/impl/AuthServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/AuthServiceImpl.java)

2. Главное окно чата (после успешного входа)
   - Файл интерфейса: [src/main/resources/static/index.html](src/main/resources/static/index.html)
   - UI-логика: [src/main/resources/static/js/chat.js](src/main/resources/static/js/chat.js)
   - Универсальный API-клиент: [src/main/resources/static/js/api.js](src/main/resources/static/js/api.js)
   - WebSocket-клиент: [src/main/resources/static/js/websocket.js](src/main/resources/static/js/websocket.js)

3. Список чатов и открытие чата
   - Контроллер чатов: [src/main/java/com/kp/lanchat/controller/ChatController.java](src/main/java/com/kp/lanchat/controller/ChatController.java)
   - Сервис: [src/main/java/com/kp/lanchat/service/ChatService.java](src/main/java/com/kp/lanchat/service/ChatService.java) -> реализация [src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java)
   - Репозитории: [src/main/java/com/kp/lanchat/repository/ChatRepository.java](src/main/java/com/kp/lanchat/repository/ChatRepository.java), [src/main/java/com/kp/lanchat/repository/ChatMemberRepository.java](src/main/java/com/kp/lanchat/repository/ChatMemberRepository.java)

4. Просмотр и отправка сообщений
   - REST-контроллер сообщений: [src/main/java/com/kp/lanchat/controller/MessageController.java](src/main/java/com/kp/lanchat/controller/MessageController.java)
   - Бизнес-логика: [src/main/java/com/kp/lanchat/service/MessageService.java](src/main/java/com/kp/lanchat/service/MessageService.java) -> реализация [src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java)
   - Репозиторий сообщений: [src/main/java/com/kp/lanchat/repository/MessageRepository.java](src/main/java/com/kp/lanchat/repository/MessageRepository.java)
   - Сущности: [src/main/java/com/kp/lanchat/entity/Message.java](src/main/java/com/kp/lanchat/entity/Message.java), [src/main/java/com/kp/lanchat/entity/Users.java](src/main/java/com/kp/lanchat/entity/Users.java)

5. Отправка вложения (файл)
   - На клиенте: input type=file и логика отправки в [src/main/resources/static/js/chat.js](src/main/resources/static/js/chat.js) через `api.upload`
   - REST-эндпоинт: `POST /api/messages/chat/{chatId}/attachment` в [src/main/java/com/kp/lanchat/controller/MessageController.java](src/main/java/com/kp/lanchat/controller/MessageController.java)
   - Обработка и сохранение: [src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java) -> использует сервис хранения файлов [src/main/java/com/kp/lanchat/service/FileStorageService.java](src/main/java/com/kp/lanchat/service/FileStorageService.java)
   - Файлы сохраняются в папке `uploads/files` и доступны через контроллер ресурсов (см. `WebMvcConfig`).

6. Реалтайм-уведомления через WebSocket
   - Серверный WebSocket-контроллер: [src/main/java/com/kp/lanchat/websocket/ChatWebSocketController.java](src/main/java/com/kp/lanchat/websocket/ChatWebSocketController.java)
   - Конфигурация WebSocket: [src/main/java/com/kp/lanchat/config/WebSocketConfig.java](src/main/java/com/kp/lanchat/config/WebSocketConfig.java)
   - Отправка сообщений через STOMP: [src/main/java/com/kp/lanchat/service/WebSocketNotificationService.java](src/main/java/com/kp/lanchat/service/WebSocketNotificationService.java)
   - Клиент подписывается на `/topic/chat/{chatId}` и `/topic/chat/{chatId}/status` в [src/main/resources/static/js/websocket.js](src/main/resources/static/js/websocket.js)

7. Просмотр участников и IP
   - Запрос участников: [GET /api/chats/{chatId}/members] -> [src/main/java/com/kp/lanchat/controller/ChatController.java](src/main/java/com/kp/lanchat/controller/ChatController.java)
   - Логика получения: [src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java)
   - DTO участника: [src/main/java/com/kp/lanchat/dto/chat/ChatMemberInfoResponse.java](src/main/java/com/kp/lanchat/dto/chat/ChatMemberInfoResponse.java)

8. Экспорт истории чата
   - Эндпоинт экспорта: [GET /api/messages/chat/{chatId}/export] в [src/main/java/com/kp/lanchat/controller/MessageController.java](src/main/java/com/kp/lanchat/controller/MessageController.java)
   - Формирование текста: [src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java](src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java)
   - Клиент скачивает файл через blob (реализовано в `chat.js`).

9. Безопасность и JWT
   - Генерация и валидация токенов: [src/main/java/com/kp/lanchat/security/JwtService.java](src/main/java/com/kp/lanchat/security/JwtService.java)
   - Фильтр аутентификации: [src/main/java/com/kp/lanchat/security/JwtAuthFilter.java](src/main/java/com/kp/lanchat/security/JwtAuthFilter.java)
   - Конфигурация безопасности: [src/main/java/com/kp/lanchat/security/SecurityConfig.java](src/main/java/com/kp/lanchat/security/SecurityConfig.java)
   - Пользователь для Spring Security: [src/main/java/com/kp/lanchat/security/CustomUserDetailsService.java](src/main/java/com/kp/lanchat/security/CustomUserDetailsService.java)

10. Полезные точки входа при отладке
    - Точка старта приложения: [src/main/java/com/kp/lanchat/LanChatApplication.java](src/main/java/com/kp/lanchat/LanChatApplication.java)
    - Конфигурация отдачи загруженных файлов: [src/main/java/com/kp/lanchat/config/WebMvcConfig.java](src/main/java/com/kp/lanchat/config/WebMvcConfig.java)

Эта последовательность описывает обычный пользовательский путь: от страницы входа -> main UI -> выбор/создание чата -> отправка текста/файла -> получение real-time уведомлений и экспорт истории.

---

# 1. `pom.xml`

Назначение файла
- Определяет Maven-проект, зависимости и плагины.
- Настраивает сборку Spring Boot приложения.

Основной функционал
- Описывает зависимость от Spring Boot, Spring Security, Web, WebSocket, JPA, PostgreSQL, Lombok.
- Определяет артефакт `lan-chat` и версию Java.
- Управляет компиляцией проекта и ресурсами.

Ключевые элементы
- `<groupId>com.kp</groupId>` и `<artifactId>lan-chat</artifactId>`.
- Зависимости для `spring-boot-starter-web`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-websocket`, `jjwt`, `postgresql`, `lombok`.
- Плагин `spring-boot-maven-plugin`.

Взаимодействие
- Используется системой сборки Maven.
- Обеспечивает загрузку библиотек для всего проекта.

Технологии
- Maven, Spring Boot, Lombok.

Важные особенности
- При сборке проект автоматически пакует jar и включает все зависимые библиотеки.
- Использует `maven-compiler-plugin` для компиляции на Java 21.

Пример использования
- `mvn -DskipTests package`

---

# 2. `README.md`

Назначение файла
- Предоставляет высокоуровневое руководство по проекту.
- Описывает стек, запуск и основные эндпоинты.

Основной функционал
- Содержит инструкции по начальной установке и запуску.
- Описывает API и WebSocket-схему.
- Перечисляет реализованный функционал.

Ключевые разделы
- Быстрый запуск
- Основные REST-эндпоинты
- Описание WebSocket
- Структура проекта
- Сборка

Взаимодействие
- Документирует работу frontend и backend компонентов.

Технологии
- Markdown.

Важные особенности
- Описывает доступность сервера в локальной сети (`0.0.0.0:8080`).
- Поддерживает запуск через `mvn spring-boot:run`.

---

# 3. `src/main/resources/application.yml`

Назначение файла
- Конфигурирует параметры Spring Boot и окружения.

Основной функционал
- Настройка сервера и адреса.
- Параметры подключения к PostgreSQL.
- Настройка `multipart` для загрузки файлов.
- Параметры JPA и Hibernate.
- Ключ и время жизни JWT.

Ключевые поля
- `server.port`, `server.address`
- `spring.datasource.url`, `username`, `password`
- `spring.jpa.hibernate.ddl-auto`, `open-in-view`
- `app.upload.dir`
- `app.jwt.secret`, `app.jwt.expiration-ms`

Взаимодействие
- Используется приложением Spring Boot при старте.
- Влияет на работу хранилища файлов и JWT.

Технологии
- YAML, Spring Boot configuration.

Важные особенности
- Установлен `open-in-view: false` для безопасной работы с JPA.
- `ddl-auto: update` обеспечивает автоматическое обновление схемы.

---

# 4. `src/main/resources/db/schema.sql`

Назначение файла
- SQL-скрипт инициализации схемы БД.

Основной функционал
- Создаёт таблицы `users`, `chat`, `chat_member`, `message`.
- Определяет внешние ключи и уникальные ограничения.

Ключевые таблицы
- `users` с логином, тегом, паролем, аватаром, IP и временем создания.
- `chat` с типом, заголовком, создателем и датой.
- `chat_member` для связи пользователей с чатами.
- `message` с текстом, статусом, датой и состоянием.

Взаимодействие
- Схема соответствует JPA-сущностям проекта.

Технологии
- PostgreSQL DDL.

Важные особенности
- Уникальные ограничения для `username`, `tag` и сочетания `chat_id + user_id`.

---

# 5. `src/main/resources/static/index.html`

Назначение файла
- Главная веб-страница чата после входа.

Основной функционал
- Отображает список чатов, профиль пользователя и окно сообщений.
- Включает поиск пользователей, фильтр сообщений, экспорт и загрузку файлов.
- Содержит кнопку `!` для показа IP-информации по участникам.

Ключевые элементы
- `#chatList` — список доступных чатов.
- `#messages` — контейнер сообщений.
- `#messageForm` — форма отправки сообщений.
- `#clientInfoBtn` — кнопка вызова окна информации о клиентах.
- `#clientInfoModal` — модальное окно со списком участников.

Взаимодействие
- Используется `chat.js`, `api.js`, `websocket.js`.
- Загружает стили из `css/styles.css`.

Технологии
- HTML5.

Важные особенности
- Интегрирован с SockJS и STOMP.
- Поддерживает мобильное устройство через адаптивные стили.

---

# 6. `src/main/resources/static/login.html`

Назначение файла
- Страница входа пользователя.

Основной функционал
- Содержит форму для ввода логина и пароля.
- Отправляет запрос на `/api/auth/login`.
- Сохраняет токен в `localStorage`.

Ключевые элементы
- Поля `username` и `password`.
- Кнопка входа.
- Ссылка на регистрацию.

Взаимодействие
- Работает через скрипт `auth.js`.

Технологии
- HTML5.

Важные особенности
- Безопасность реализована через JWT.

---

# 7. `src/main/resources/static/register.html`

Назначение файла
- Страница регистрации нового пользователя.

Основной функционал
- Форма регистрации с `username`, `tag`, `displayName`, `password`.
- Отправляет данные на `/api/auth/register`.
- Перенаправляет на `login.html` после успешной регистрации.

Ключевые элементы
- Поля регистрации.
- Кнопка создания аккаунта.

Взаимодействие
- Работает через `auth.js`.

Технологии
- HTML5.

---

# Работа от начала до конца

1. Открываем `login.html`.
   - Вводим `username` и `password`.
   - Скрипт `src/main/resources/static/js/auth.js` отправляет POST-запрос на `/api/auth/login`.
   - При успешной авторизации JWT сохраняется в `localStorage` и происходит переход на `index.html`.

2. Если пользователя ещё нет, открываем `register.html`.
   - Форма регистрации отправляет данные на `/api/auth/register`.
   - После успешной регистрации токен сохраняется и пользователь попадает на главную страницу чата.

3. На главной странице `index.html` сначала выполняется `src/main/resources/static/js/chat.js`.
   - Загружается профиль пользователя через `/api/users/me`.
   - Загружаются чаты через `/api/chats`.
   - Инициализируется WebSocket-подключение `src/main/resources/static/js/websocket.js`.

4. Открытие чата и загрузка истории.
   - При выборе чата `chat.js` вызывает `openChat()`.
   - Подписывается на топики STOMP `/topic/chat/{chatId}` и `/topic/chat/{chatId}/status`.
   - Загружает историю сообщений из `/api/messages/chat/{chatId}`.
   - Помечает чат как прочитанный через POST `/api/messages/chat/{chatId}/read`.

5. Отправка сообщений.
   - Если WebSocket подключён, `chat.js` отправляет сообщение через `/app/chat/{chatId}/send`.
   - Если WebSocket недоступен, используется REST POST `/api/messages/chat/{chatId}`.
   - Сообщения отображаются с помощью функции `renderMessage()`.

6. Вложения, редактирование и удаление.
   - Загрузка файла выполняется через `API.upload()` и эндпоинт `/api/messages/chat/{chatId}/attachment`.
   - Редактирование сообщения происходит через PUT `/api/messages/{id}`.
   - Удаление сообщения — через DELETE `/api/messages/{id}`.

7. Дополнительные функции.
   - Поиск пользователей в `chat.js` вызывает `/api/users/search`.
   - Команда для создания группового чата отправляет `/api/chats`.
   - Фильтрация сообщений — `/api/messages/chat/{chatId}/search` и `/api/messages/chat/{chatId}/filter`.
   - Экспорт истории — `/api/messages/chat/{chatId}/export`.

Важные особенности
- Отправляет IP-адрес при регистрации на сервер.

---

# 8. `src/main/resources/static/css/styles.css`

Назначение файла
- Оформляет внешний вид всех страниц.

Основной функционал
- Описывает тёмную тему, сетку интерфейса, модальные окна.
- Управляет компоновкой чат-поля и сайдбара.
- Задаёт стили для кнопок, сообщений и попапов.

Ключевые секции
- `body`, `auth-card`, `.layout`, `.sidebar`, `.chat-header`, `.messages`, `.composer`.
- Стили для `.msg-row`, `.msg-bubble`, `.msg-actions`.
- Новые стили для `.chat-title-row` и `.client-info-row`.

Взаимодействие
- Применяется к `index.html`, `login.html`, `register.html`.

Технологии
- CSS3.

Важные особенности
- Использует переменные CSS (`--bg`, `--surface`, `--accent`).
- Поддерживает адаптивность через media query.

---

# 9. `src/main/resources/static/js/api.js`

Назначение файла
- Универсальная клиентская обёртка `fetch` для REST API.

Основной функционал
- Добавляет JWT в заголовки запросов.
- Выполняет `GET`, `POST`, `PUT`, `PATCH`, `DELETE` и загрузку файлов.
- Обрабатывает 401/403 как `UNAUTHORIZED`.

Ключевые методы
- `authHeaders()`
- `jsonHeaders()`
- `get(url)`, `post(url, body)`, `put(url, body)`, `patch(url)`, `del(url)`
- `upload(url, formData)`

Взаимодействие
- Используется всеми frontend-скриптами.
- Передаёт JWT токен на сервер.

Технологии
- JavaScript (ES modules).

Важные особенности
- Упрощает повторное использование API.
- В `upload` не устанавливает `Content-Type`, чтобы браузер сам указал boundary.

---

# 10. `src/main/resources/static/js/auth.js`

Назначение файла
- Реализует логику страниц входа и регистрации.

Основной функционал
- Собирает данные форм, отправляет запросы на `/api/auth/login` и `/api/auth/register`.
- Сохраняет JWT в `localStorage`.
- Перенаправляет на `index.html` после успешной авторизации.

Ключевые функции
- `handleLogin()`
- `handleRegister()`
- `getFormData()`

Взаимодействие
- Работает со страницами `login.html` и `register.html`.
- Использует `api.js`.

Технологии
- JavaScript.

Важные особенности
- Передаёт IP на сервер через `AuthController` косвенно из браузерного запроса.

---

# 11. `src/main/resources/static/js/chat.js`

Назначение файла
- Управляет главным интерфейсом чата.

Основной функционал
- Загружает профиль пользователя и список чатов.
- Открывает чат, отображает историю сообщений.
- Отправляет текстовые сообщения и файлы.
- Фильтрует сообщения, экспортирует историю и показывает информацию о клиентах.

Ключевые функции
- `loadProfile()`
- `loadChats()`
- `openChat(chat)`
- `renderMessage(m)`
- `editMessage(id, oldContent)`
- `deleteMessage(id)`
- `renderClientInfo(members)`

Взаимодействие
- Запрашивает `/api/users/me`, `/api/chats`, `/api/messages/chat/{id}`, `/api/chats/{id}/members`.
- Работает с `websocket.js` для real-time.
- Взаимодействует с DOM `index.html`.

Технологии
- JavaScript ES modules.

Важные особенности
- Показывает подпись статуса сообщений: `отправлено`, `доставлено`, `прочитано`.
- Добавлена кнопка `!` для показа IP участников.
- Удерживает состояние текущего чата и типа.

---

# 12. `src/main/resources/static/js/websocket.js`

Назначение файла
- Осуществляет подключение через SockJS и STOMP.

Основной функционал
- Создаёт соединение `/ws` с заголовком Authorization.
- Подписывается на сообщения и статусы чата.
- Позволяет отправлять сообщения по WebSocket.

Ключевые функции
- `connectSocket(token, onConnect, onDisconnect)`
- `sendViaSocket(stompClient, chatId, content)`
- `subscribeChat(stompClient, chatId, callbacks)`

Взаимодействие
- Используется `chat.js`.
- Обменивается сообщениями с `ChatWebSocketController`.

Технологии
- JavaScript, SockJS, STOMP.

Важные особенности
- Реализует автоматическое подключение и переподписку.


---

# 13. `src/main/java/com/kp/lanchat/LanChatApplication.java`

Назначение файла
- Точка входа Spring Boot приложения.

Основной функционал
- Запускает контекст Spring Boot.

Ключевые элементы
- Аннотация `@SpringBootApplication`
- Метод `main(String[] args)`.

Взаимодействие
- Инициирует загрузку всех конфигураций и компонентов.

Технологии
- Spring Boot.

Важные особенности
- Запускается JVM-приложение.

---

# 14. `src/main/java/com/kp/lanchat/config/CorsConfig.java`

Назначение файла
- Настраивает правила CORS для приложения.

Основной функционал
- Разрешает кросс-доменные запросы от frontend.

Ключевые элементы
- Метод `CorsConfigurationSource corsConfigurationSource()`.

Взаимодействие
- Используется в `SecurityConfig` или Spring Boot автоматически.

Технологии
- Spring MVC, CORS.

Важные особенности
- Позволяет клиентам из LAN обращаться к API.

---

# 15. `src/main/java/com/kp/lanchat/config/WebMvcConfig.java`

Назначение файла
- Настраивает доступ к статическим ресурсам и загрузку файлов.

Основной функционал
- Настраивает `ResourceHandler` для папки `uploads/`.

Ключевые элементы
- Метод `addResourceHandlers(ResourceHandlerRegistry registry)`.

Взаимодействие
- Делает файлы из `uploads/avatars` и `uploads/files` доступными по HTTP.

Технологии
- Spring MVC.

Важные особенности
- Обеспечивает отдачу медиа-файлов.

---

# 16. `src/main/java/com/kp/lanchat/config/WebSocketConfig.java`

Назначение файла
- Конфигурирует WebSocket и STOMP.

Основной функционал
- Регистрирует endpoint `/ws` с SockJS.
- Включает брокер сообщений `/topic`.
- Настраивает приложение `destinationPrefixes`.

Ключевые элементы
- `registerStompEndpoints(StompEndpointRegistry registry)`
- `configureMessageBroker(MessageBrokerRegistry registry)`

Взаимодействие
- Подключается к `ChatWebSocketController`.
- Используется `WebSocketAuthInterceptor`.

Технологии
- Spring WebSocket, STOMP.

Важные особенности
- Позволяет клиентам подключаться через SockJS в LAN.

---

# 17. `src/main/java/com/kp/lanchat/controller/AuthController.java`

Назначение файла
- Обрабатывает регистрацию и вход.

Основной функционал
- Принимает POST-запросы `/api/auth/register` и `/api/auth/login`.
- Передаёт IP-адрес клиента в сервис аутентификации.

Ключевые методы
- `register(RegisterRequest request, HttpServletRequest servletRequest)`
- `login(LoginRequest request, HttpServletRequest servletRequest)`

Взаимодействие
- Вызывает `AuthService.register()` и `AuthService.login()`.

Технологии
- Spring MVC, HttpServletRequest.

Важные особенности
- Фиксирует IP клиента при авторизации.

---

# 18. `src/main/java/com/kp/lanchat/controller/ChatController.java`

Назначение файла
- Управляет созданием чатов и получением списка чатов.

Основной функционал
- `POST /api/chats` создаёт приватный или групповой чат.
- `GET /api/chats` возвращает чаты текущего пользователя.
- `GET /api/chats/{chatId}/members` возвращает участников чата с IP.

Ключевые методы
- `create(request, authentication)`
- `myChats(authentication)`
- `members(chatId, authentication)`

Взаимодействие
- Взаимодействует с `ChatService`.

Технологии
- Spring MVC, валидация `@Valid`.

Важные особенности
- Защищает доступ к списку участников проверкой аутентификации.

---

# 19. `src/main/java/com/kp/lanchat/controller/MessageController.java`

Назначение файла
- Обрабатывает REST API для сообщений.

Основной функционал
- Отправляет текст и файлы в чат.
- Редактирует и удаляет сообщения.
- Возвращает историю, поиск, фильтр, экспорт и статус.

Ключевые методы
- `send(chatId, request, auth)`
- `sendAttachment(chatId, file, content, auth)`
- `edit(messageId, request, auth)`
- `delete(messageId, auth)`
- `history(chatId)`
- `search(chatId, keyword)`
- `filter(chatId, from, to)`
- `status(messageId, status, auth)`
- `markRead(chatId, auth)`
- `export(chatId)`

Взаимодействие
- Обращается к `MessageService`.
- Возвращает `ByteArrayResource` для экспорта.

Технологии
- Spring MVC, `ResponseEntity`, `MediaType`.

Важные особенности
- Экспорт истории работает как скачивание `.txt`.
- Загрузка файла осуществляется через `multipart/form-data`.

---

# 20. `src/main/java/com/kp/lanchat/controller/UserController.java`

Назначение файла
- Предоставляет REST API пользователей.

Основной функционал
- Поиск пользователей.
- Возврат своего профиля.
- Загрузка аватара.

Ключевые методы
- `search(q)`
- `me(authentication)`
- `profile(username)`
- `uploadAvatar(file, authentication)`

Взаимодействие
- Взаимодействует с `UserService`.

Технологии
- Spring MVC, `MultipartFile`.

Важные особенности
- Возвращает `UserResponse` с IP и URL аватара.

---

# 21. `src/main/java/com/kp/lanchat/dto/auth/RegisterRequest.java`

Назначение файла
- DTO для данных регистрации.

Основной функционал
- Содержит `username`, `tag`, `password`, `displayName`.

Ключевые поля
- `@NotBlank` на `username`, `tag`, `password`.

Взаимодействие
- Используется в `AuthController`.

Технологии
- Jakarta Validation.

---

# 22. `src/main/java/com/kp/lanchat/dto/auth/LoginRequest.java`

Назначение файла
- DTO для данных входа.

Основной функционал
- Содержит `username` и `password`.

Ключевые поля
- `@NotBlank` на оба поля.

Взаимодействие
- Используется в `AuthController`.

Технологии
- Jakarta Validation.

---

# 23. `src/main/java/com/kp/lanchat/dto/auth/AuthResponse.java`

Назначение файла
- DTO для ответа после входа или регистрации.

Основной функционал
- Возвращает `token`, `username`, `displayName`, `tag`, `avatarUrl`.

Ключевые поля
- JWT токен.

Взаимодействие
- Формируется `AuthServiceImpl`.

Технологии
- Lombok `@Data`, `@Builder`.

---

# 24. `src/main/java/com/kp/lanchat/dto/chat/CreateChatRequest.java`

Назначение файла
- DTO для создания чатов.

Основной функционал
- Содержит тип чата, заголовок и список участников.

Ключевые поля
- `ChatType type`
- `String title`
- `List<Long> participantIds`

Взаимодействие
- Используется в `ChatController` и `ChatService`.

Технологии
- Lombok.

---

# 25. `src/main/java/com/kp/lanchat/dto/chat/ChatResponse.java`

Назначение файла
- DTO для ответа списка чатов.

Основной функционал
- Содержит `id`, `type`, `title`, `counterpartUsername`, `counterpartTag`, `createdByUsername`, `createdAt`.

Взаимодействие
- Формируется `ChatServiceImpl`.
- Используется в `chat.js`.

Технологии
- Lombok.

---

# 26. `src/main/java/com/kp/lanchat/dto/chat/ChatMemberInfoResponse.java`

Назначение файла
- DTO для информации об участниках чата.

Основной функционал
- Передаёт `id`, `username`, `displayName`, `tag`, `avatarUrl`, `lastKnownIp`.

Взаимодействие
- Возвращается из `ChatController` через `ChatService`.
- Используется в `chat.js` для показа IP участников.

Технологии
- Lombok.

---

# 27. `src/main/java/com/kp/lanchat/dto/message/MessageRequest.java`

Назначение файла
- DTO для содержимого сообщений.

Основной функционал
- Содержит `content` для текста сообщения.

Ключевые поля
- `@NotBlank`.

Взаимодействие
- Используется в `MessageController` и `MessageService`.

Технологии
- Jakarta Validation.

---

# 28. `src/main/java/com/kp/lanchat/dto/message/MessageResponse.java`

Назначение файла
- DTO для ответа сообщений.

Основной функционал
- Содержит `id`, `chatId`, `senderUsername`, `senderAvatarUrl`, `content`, `attachmentUrl`, `attachmentName`, `status`, `sentAt`, `editedAt`, `deleted`.

Взаимодействие
- Формируется `MessageServiceImpl`.
- Отображается в `chat.js`.

Технологии
- Lombok `@Data`, `@Builder`.

---

# 29. `src/main/java/com/kp/lanchat/dto/message/MessageStatusEvent.java`

Назначение файла
- DTO для событий изменения статуса сообщений.

Основной функционал
- Передаёт `messageId`, `chatId`, `status`.

Взаимодействие
- Используется для уведомлений WebSocket.
- Формируется в `MessageServiceImpl`.

Технологии
- Lombok.

---

# 30. `src/main/java/com/kp/lanchat/dto/user/UserResponse.java`

Назначение файла
- DTO для данных пользователя.

Основной функционал
- Содержит `id`, `username`, `displayName`, `tag`, `avatarUrl`, `lastKnownIp`.

Взаимодействие
- Формируется `UserServiceImpl`.
- Используется в `UserController` и `chat.js`.

Технологии
- Lombok.

---

# 31. `src/main/java/com/kp/lanchat/entity/Users.java`

Назначение файла
- JPA-сущность пользователя.

Основной функционал
- Содержит поля учетной записи, пароль, тег, отображаемое имя, аватар и IP.

Ключевые поля
- `username`, `tag`, `passwordHash`, `displayName`, `avatarUrl`, `lastKnownIp`, `createdAt`.

Взаимодействие
- Используется всеми сервисами работы с пользователями и аутентификацией.

Технологии
- JPA, Lombok.

Важные особенности
- Поле `lastKnownIp` обновляется при регистрации и входе.

---

# 32. `src/main/java/com/kp/lanchat/entity/Chat.java`

Назначение файла
- JPA-сущность чата.

Основной функционал
- Хранит тип, заголовок, создателя и дату создания чата.

Ключевые поля
- `type`, `title`, `createdBy`, `createdAt`.

Взаимодействие
- Связан с `ChatMember` и `Message`.

Технологии
- JPA.

---

# 33. `src/main/java/com/kp/lanchat/entity/ChatMember.java`

Назначение файла
- JPA-сущность участника чата.

Основной функционал
- Объединяет `Chat` и `Users`.
- Хранит дату присоединения.

Взаимодействие
- Используется `ChatServiceImpl` и `ChatMemberRepository`.

Технологии
- JPA.

---

# 34. `src/main/java/com/kp/lanchat/entity/Message.java`

Назначение файла
- JPA-сущность сообщения.

Основной функционал
- Хранит ссылку на чат, отправителя, текст, статус и даты.
- Содержит поля для вложений `attachmentUrl` и `attachmentName`.

Ключевые поля
- `chat`, `sender`, `content`, `status`, `sentAt`, `editedAt`, `deletedAt`, `attachmentUrl`, `attachmentName`.

Взаимодействие
- Используется `MessageServiceImpl`, `MessageRepository`.

Технологии
- JPA.

---

# 35. `src/main/java/com/kp/lanchat/entity/enums/ChatType.java`

Назначение файла
- Enum типа чата.

Основной функционал
- Определяет `PRIVATE` и `GROUP`.

Взаимодействие
- Используется в `Chat`, `ChatResponse`, `CreateChatRequest`.

---

# 36. `src/main/java/com/kp/lanchat/entity/enums/MessageStatus.java`

Назначение файла
- Enum статуса сообщения.

Основной функционал
- Определяет `SENT`, `DELIVERED`, `READ`.

Взаимодействие
- Используется в `Message`, `MessageResponse`, статусных эндпоинтах.

---

# 37. `src/main/java/com/kp/lanchat/exception/GlobalExceptionHandler.java`

Назначение файла
- Обрабатывает исключения на уровне приложения.

Основной функционал
- Преобразует исключения в HTTP-ответы.
- Возвращает структуру с `error`.

Ключевые элементы
- `@ControllerAdvice`
- Методы `handle...`.

Взаимодействие
- Применяется глобально ко всем контроллерам.

Технологии
- Spring MVC.

---

# 38. `src/main/java/com/kp/lanchat/repository/UsersRepository.java`

Назначение файла
- Репозиторий для пользователей.

Основной функционал
- Ищет пользователей по `username`, `tag`, `email`.

Ключевые методы
- `findByUsername(String username)`
- `findByUsernameContainingIgnoreCaseOrTagContainingIgnoreCase(String username, String tag)`

Взаимодействие
- Используется в сервисах `AuthServiceImpl`, `UserServiceImpl`, `ChatServiceImpl`, `MessageServiceImpl`.

Технологии
- Spring Data JPA.

---

# 39. `src/main/java/com/kp/lanchat/repository/ChatRepository.java`

Назначение файла
- Репозиторий для чатов.

Основной функционал
- Предоставляет базовые операции CRUD для `Chat`.

Взаимодействие
- Используется `ChatServiceImpl`.

Технологии
- Spring Data JPA.

---

# 40. `src/main/java/com/kp/lanchat/repository/ChatMemberRepository.java`

Назначение файла
- Репозиторий для участников чатов.

Основной функционал
- Ищет участников по `userId` и `chatId`.
- Проверяет существование членства.

Ключевые методы
- `findByUser_Id(Long userId)`
- `findByChat_Id(Long chatId)`
- `existsByChat_IdAndUser_Username(Long chatId, String username)`

Взаимодействие
- Используется `ChatServiceImpl`, `MessageServiceImpl`.

Технологии
- Spring Data JPA.

---

# 41. `src/main/java/com/kp/lanchat/repository/MessageRepository.java`

Назначение файла
- Репозиторий для сообщений.

Основной функционал
- Ищет историю, фильтры, поиск и непрочитанные сообщения.

Ключевые методы
- `findByChat_IdOrderBySentAtAsc(Long chatId)`
- `findByChat_IdAndContentContainingIgnoreCaseAndDeletedAtIsNullOrderBySentAtAsc(Long chatId, String keyword)`
- `findByChat_IdAndSentAtBetweenAndDeletedAtIsNullOrderBySentAtAsc(Long chatId, LocalDateTime from, LocalDateTime to)`
- `findByChat_IdAndSender_UsernameNotAndDeletedAtIsNull(Long chatId, String username)`

Взаимодействие
- Используется `MessageServiceImpl`.

Технологии
- Spring Data JPA.

---

# 42. `src/main/java/com/kp/lanchat/security/CustomUserDetailsService.java`

Назначение файла
- Подгружает пользователя для Spring Security.

Основной функционал
- Находит `Users` по имени и возвращает `UserDetails`.

Ключевые методы
- `loadUserByUsername(String username)`.

Взаимодействие
- Используется `SecurityConfig`.

Технологии
- Spring Security.

---

# 43. `src/main/java/com/kp/lanchat/security/JwtAuthFilter.java`

Назначение файла
- Извлекает JWT из заголовка `Authorization`.

Основной функционал
- Проверяет токен и аутентифицирует пользователя.

Ключевые шаги
- `doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)`
- Получает токен из заголовка.
- Проверяет валидность и устанавливает `SecurityContext`.

Взаимодействие
- Использует `JwtService`.
- Встраивается в `SecurityConfig`.

Технологии
- Spring Security, JWT.

---

# 44. `src/main/java/com/kp/lanchat/security/JwtService.java`

Назначение файла
- Управляет JWT-токенами.

Основной функционал
- Создаёт и проверяет JWT.
- Считывает имя пользователя из токена.

Ключевые методы
- `generateToken(String username)`
- `validateToken(String token)`
- `extractUsername(String token)`

Взаимодействие
- Используется `AuthServiceImpl`, `JwtAuthFilter`, `WebSocketAuthInterceptor`.

Технологии
- JJWT, Spring Boot.

---

# 45. `src/main/java/com/kp/lanchat/security/SecurityConfig.java`

Назначение файла
- Настраивает безопасность HTTP и WebSocket.

Основной функционал
- Разрешает публичный доступ к `/login.html`, `/register.html`, `/api/auth/**`.
- Защищает остальные API.
- Добавляет фильтр JWT.

Ключевые элементы
- `SecurityFilterChain`
- Настройка CSRF, CORS, фильтров.

Взаимодействие
- Включает `JwtAuthFilter`.

Технологии
- Spring Security.

---

# 46. `src/main/java/com/kp/lanchat/security/WebSocketAuthInterceptor.java`

Назначение файла
- Авторизует WebSocket-соединения.

Основной функционал
- Извлекает JWT из STOMP заголовков.
- Аутентифицирует пользователя для WebSocket-сессии.

Ключевые методы
- `preSend(Message<?> message, MessageChannel channel)`.

Взаимодействие
- Используется в `WebSocketConfig`.

Технологии
- Spring WebSocket.

---

# 47. `src/main/java/com/kp/lanchat/service/AuthService.java`

Назначение файла
- Интерфейс бизнес-логики аутентификации.

Основной функционал
- Определяет методы регистрации и входа.

Ключевые методы
- `register(RegisterRequest request, String ipAddress)`
- `login(LoginRequest request, String ipAddress)`

Взаимодействие
- Реализуется `AuthServiceImpl`.

---

# 48. `src/main/java/com/kp/lanchat/service/ChatService.java`

Назначение файла
- Интерфейс бизнес-логики чатов.

Основной функционал
- Управляет созданием чатов, списком чатов и участниками.

Ключевые методы
- `createChat(CreateChatRequest request, String currentUsername)`
- `getMyChats(String currentUsername)`
- `getChatMembers(Long chatId, String currentUsername)`

Взаимодействие
- Реализуется в `ChatServiceImpl`.

---

# 49. `src/main/java/com/kp/lanchat/service/FileStorageService.java`

Назначение файла
- Сохраняет файлы на сервере.

Основной функционал
- Загружает аватары и произвольные вложения.

Ключевые методы
- `storeAvatar(MultipartFile file, Long userId)`
- `storeFile(MultipartFile file)`

Взаимодействие
- Используется `UserServiceImpl` и `MessageServiceImpl`.

Технологии
- Spring `MultipartFile`, NIO.

Важные особенности
- Поддерживает только безопасные расширения для аватаров.
- Сохраняет вложения в `uploads/files`.

---

# 50. `src/main/java/com/kp/lanchat/service/MessageService.java`

Назначение файла
- Интерфейс бизнес-логики сообщений.

Основной функционал
- Определяет отправку, редактирование, удаление сообщений, историю, поиск, фильтр, экспорт и статусы.

Ключевые методы
- `send(Long chatId, MessageRequest request, String currentUsername)`
- `sendAttachment(Long chatId, MultipartFile file, String content, String currentUsername)`
- `edit(Long messageId, MessageRequest request, String currentUsername)`
- `delete(Long messageId, String currentUsername)`
- `history(Long chatId)`
- `search(Long chatId, String keyword)`
- `filterByPeriod(Long chatId, LocalDateTime from, LocalDateTime to)`
- `updateStatus(Long messageId, MessageStatus status, String username)`
- `markChatAsRead(Long chatId, String username)`
- `exportToTxt(Long chatId)`

Взаимодействие
- Реализуется в `MessageServiceImpl`.

---

# 51. `src/main/java/com/kp/lanchat/service/UserService.java`

Назначение файла
- Интерфейс бизнес-логики пользователей.

Основной функционал
- Описывает поиск, получение профиля и загрузку аватара.

Ключевые методы
- `search(String q)`
- `me(String username)`
- `uploadAvatar(String username, MultipartFile file)`

Взаимодействие
- Реализуется в `UserServiceImpl`.

---

# 52. `src/main/java/com/kp/lanchat/service/WebSocketNotificationService.java`

Назначение файла
- Сервис рассылки WebSocket уведомлений.

Основной функционал
- Отправляет обновления о новых сообщениях и статусах.

Ключевые методы
- `broadcastMessage(MessageResponse message)`
- `broadcastStatus(MessageStatusEvent statusEvent)`

Взаимодействие
- Используется `MessageServiceImpl` и `ChatWebSocketController`.

Технологии
- Spring Messaging.

---

# 53. `src/main/java/com/kp/lanchat/service/impl/AuthServiceImpl.java`

Назначение файла
- Реализует регистрацию и авторизацию.

Основной функционал
- Валидирует уникальность `username` и `tag`.
- Хеширует пароль BCrypt.
- Обновляет поле `lastKnownIp`.
- Генерирует JWT.

Ключевые методы
- `register(RegisterRequest request, String ipAddress)`
- `login(LoginRequest request, String ipAddress)`

Взаимодействие
- Использует `UsersRepository` и `JwtService`.

Технологии
- Spring Security, BCrypt, JWT.

---

# 54. `src/main/java/com/kp/lanchat/service/impl/ChatServiceImpl.java`

Назначение файла
- Реализует бизнес-логику создания чатов и участников.

Основной функционал
- Создаёт приватные и групповые чаты.
- Находит существующие приватные диалоги.
- Генерирует DTO чатов для текущего пользователя.
- Возвращает список участников с IP.

Ключевые методы
- `createChat(CreateChatRequest request, String currentUsername)`
- `getMyChats(String currentUsername)`
- `getChatMembers(Long chatId, String currentUsername)`

Взаимодействие
- Использует `ChatRepository`, `ChatMemberRepository`, `UsersRepository`.

Технологии
- Spring Transactional.

Важные особенности
- Проверяет участие пользователя в чате.
- Возвращает IP-данные участников через `ChatMemberInfoResponse`.

---

# 55. `src/main/java/com/kp/lanchat/service/impl/MessageServiceImpl.java`

Назначение файла
- Реализует CRUD и дополнительные операции над сообщениями.

Основной функционал
- Сохраняет текстовые и файловые сообщения.
- Обрабатывает редактирование, удаление, статус и прочтение.
- Возвращает историю, поиск, фильтрацию и экспорт.

Ключевые методы
- `send(Long chatId, MessageRequest request, String currentUsername)`
- `sendAttachment(Long chatId, MultipartFile file, String content, String currentUsername)`
- `edit(Long messageId, MessageRequest request, String currentUsername)`
- `delete(Long messageId, String currentUsername)`
- `history(Long chatId)`
- `search(Long chatId, String keyword)`
- `filterByPeriod(Long chatId, LocalDateTime from, LocalDateTime to)`
- `updateStatus(Long messageId, MessageStatus status, String username)`
- `markChatAsRead(Long chatId, String username)`
- `exportToTxt(Long chatId)`

Взаимодействие
- Использует `MessageRepository`, `ChatRepository`, `ChatMemberRepository`, `UsersRepository`, `FileStorageService`, `WebSocketNotificationService`.

Технологии
- Spring Transactional.

Важные особенности
- Экспорт строки выполняется внутри транзакции.
- Сохраняет вложения и включает URL файлов.

---

# 56. `src/main/java/com/kp/lanchat/service/impl/UserServiceImpl.java`

Назначение файла
- Реализует поиск и профиль пользователя.

Основной функционал
- Ищет пользователей по `username` или `tag`.
- Возвращает профиль текущего пользователя.
- Загружает и сохраняет аватар.

Ключевые методы
- `search(String q)`
- `me(String username)`
- `uploadAvatar(String username, MultipartFile file)`

Взаимодействие
- Использует `UsersRepository`, `FileStorageService`.

Технологии
- Spring Transactional.

---

# 57. `src/main/java/com/kp/lanchat/websocket/ChatWebSocketController.java`

Назначение файла
- Обрабатывает сообщения WebSocket через STOMP.

Основной функционал
- Принимает сообщения по адресу `/app/chat/{chatId}/send`.
- Пересылает данные в `MessageService.send()`.

Ключевые элементы
- `@MessageMapping("/chat/{chatId}/send")`
- `Principal principal`

Взаимодействие
- Работает с `MessageService`, `websocket.js`.

Технологии
- Spring WebSocket, STOMP.

---

## Архитектурная схема проекта

1. Клиент открывает страницу `index.html` и загружает `chat.js`, `api.js`, `websocket.js`.
2. `chat.js` запрашивает профиль пользователя через `/api/users/me` и список чатов `/api/chats`.
3. При открытии чата происходит запрос `/api/messages/chat/{chatId}` для истории.
4. Сообщения отправляются двумя способами:
   - HTTP POST `/api/messages/chat/{chatId}` для простого отправления.
   - WebSocket STOMP `/app/chat/{chatId}/send` при активном соединении.
5. `MessageServiceImpl` сохраняет сообщения в таблице `message` и уведомляет подписчиков через `WebSocketNotificationService`.
6. Статусы сообщений обновляются через PATCH `/api/messages/{messageId}/status`.
7. Файл загружается через POST `/api/messages/chat/{chatId}/attachment` и сохраняется в `uploads/files`.
8. Информация о клиентах чата запрашивается через GET `/api/chats/{chatId}/members`.
9. Серверная безопасность основана на JWT: `AuthController` выдаёт токен, `JwtAuthFilter` проверяет его для каждого запроса.
10. WebSocket авторизация выполняется `WebSocketAuthInterceptor`.
11. Сервисы JPA работают с сущностями `Users`, `Chat`, `ChatMember`, `Message`.

## Поток данных при отправке сообщения

1. Клиент нажимает отправить в чате или отправляет сообщение по WebSocket.
2. `chat.js` вызывает `MessageController.send()` или `ChatWebSocketController.send()`.
3. `MessageServiceImpl.send()` проверяет членство пользователя в чате, сохраняет сообщение в `message_repository` и вызывает `notificationService.broadcastMessage()`.
4. `WebSocketNotificationService` передаёт событие на `/topic/chat/{chatId}`.
5. Клиенты, подписанные на чат, получают сообщение и отображают его.
6. Если пользователь открыл окно информации о клиентах, `chat.js` запрашивает `/api/chats/{chatId}/members`.
7. `ChatServiceImpl.getChatMembers()` возвращает список участников с их IP.

## Рекомендации по запуску

- Обновите `src/main/resources/application.yml` с реальными параметрами PostgreSQL.
- Убедитесь, что база данных доступна.
- Запустите в командной строке: `mvn -DskipTests spring-boot:run`.
- Откройте `http://localhost:8080/login.html`.

## Возможные точки расширения

- Добавить сохранение истории WebSocket-сессий в базу.
- Расширить chat-сущность метаданными: описание, аватар группы.
- Добавить отдельную таблицу `attachment` для файлов.
- Реализовать приватные и публичные аттачи с правами доступа.
- Добавить поддержку уведомлений по email или push.
- Расширить клиентскую часть возможностью загрузки нескольких файлов.
- Реализовать автоматическое создание чата по тегу пользователя.
- Добавить отображение статуса пользователя онлайн/оффлайн.

---

## Общие замечания

- Все HTTP-эндпоинты защищены JWT.
- Файлы сохраняются локально в папке `uploads/`.
- При работе с JPA используется `@Transactional` для запросов и `readOnly` для истории.
- Архитектура разделена на контроллеры, сервисы, репозитории и DTO.
