# StalStore

Marketplace‑MVP для фанатов Stalcraft: Spring Boot backend, React веб‑клиент и Android‑приложение. Репозиторий состоит из трёх независимых модулей:

- `backend/` — REST API (Spring Boot 3 + JPA + Flyway + JWT + SSE).
- `web/` — SPA на React/Vite.
- `android/` — Java‑клиент на Retrofit/OkHttp.

## Подготовка окружения

1. Установите **PostgreSQL** (>=14) и запустите сервер на `localhost:5432`. Проверьте пользователя `postgres/postgres` или поправьте `application.yml`.
2. Выполните скрипт, который создаст базу `stalstore` и прогонит все миграции:
   ```bash
   & "C:\Program Files\PostgreSQL\16\bin\psql.exe" -U postgres -f backend/db-init.sql
   ```
3. Запустите backend:
   ```bash
   cd backend
   ./gradlew bootRun
   ```
   Сервис поднимется на `http://localhost:8080`.
4. Web‑клиент (опционально):
   ```bash
   cd web
   npm install
   npm run dev
   ```
5. Android‑клиент: откройте `android/` в Android Studio (compileSdk 34, minSdk 24) и соберите проект. URL API настраивается в `app/src/main/java/.../ApiClient.java` (`BASE_URL`). 

## Возможности API

- Аутентификация (`/auth/register`, `/auth/login`) с JWT.
- Каталог предметов (`/api/items`, `/api/items/{id}`) с фильтрами.
- Управление лотами (`/api/lots`, `/api/lots/{id}`) и ставками (`/api/lots/{id}/bids`).
- Чаты, тикеты, подписки, уведомления, административные статистики.
- SSE‑каналы: `/api/stream/bids/{lotId}` и `/api/stream/chats/{dialogId}`.

### Роли пользователей

- **ADMIN** — полный доступ к административным эндпоинтам (`/admin/**`), управлению пользователями, статистике.
- **SUPPORT** — роль техподдержки; предназначена для работы с тикетами/жалобами и получения расширенных данных (эндпоинты можно развивать в `/api/tickets`, `/api/reviews`).
- **USER** — стандартные игроки: каталог, лоты, ставки, чаты, подписки и личные тикеты.

JWT содержит поле `role`, которое фильтр `JwtAuthFilter` (backend) превращает в `ROLE_<ROLE>`. При расширении authorizations просто добавляйте `hasRole("SUPPORT")`/`hasAnyRole(...)` в `SecurityConfig`.

## Полезные файлы

- `backend/src/main/resources/application.yml` — параметры подключения к БД, JWT и т.д.
- `backend/db-init.sql` — единый SQL‑скрипт (создаёт БД и прогоняет миграции `V1...`).
- `backend/docker-compose.yml` — альтернативный способ поднять Postgres 16 (если нужен контейнер).

## Сборка

- Backend: `./gradlew build`.
- Web: `npm run build`.
- Android: сборка через Android Studio.

## Планы

- Жёстче ограничить доступы (роль‑бэйзд авторизация).
- Выравнять контракты фронтов и backend (особенно создание лотов/ставок).
- Расширить раздел `/api/stats/**` и интегрировать внешние источники цен.

| ADMIN | admin@stalstore.app | password |
| SUPPORT | support@stalstore.app | password |
