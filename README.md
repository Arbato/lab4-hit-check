# Lab4 — Hit Check

Учебная фуллстек-лаба ИТМО: проверка попадания точки в составную фигуру на плоскости
(четверть круга + прямоугольник + треугольник). Пользователь регистрируется, выбирает
координаты ползунком/вводом или тыкает точку на canvas — бэкенд считает hit-result и
сохраняет историю в PostgreSQL.

## Стек

- **Бэкенд:** Java 17, Spring Boot 3.2, Spring Data JDBC, Spring Security Crypto
  (BCrypt), Bean Validation, PostgreSQL, Gradle
- **Фронтенд:** React 18, React Router 6, PrimeReact, axios, Canvas API

## Структура

```
lab4/
├── backend/    # Spring Boot REST API, порт 8920
└── frontend/   # CRA-приложение, порт 3000, прокси на /users и /points
```

## Запуск локально

### 1. PostgreSQL

```sql
CREATE DATABASE studs;
\c studs
CREATE TABLE "user" (
    id       BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);
CREATE TABLE point (
    id             BIGSERIAL PRIMARY KEY,
    x_value        DOUBLE PRECISION,
    y_value        DOUBLE PRECISION,
    r_value        DOUBLE PRECISION,
    hit_result     BOOLEAN,
    request_time   TIME,
    execution_time BIGINT,
    user_id        BIGINT REFERENCES "user"(id) ON DELETE CASCADE
);
```

### 2. Бэкенд

```bash
cd backend
cp .env.example .env       # подставить DB_USER / DB_PASSWORD
export $(grep -v '^#' .env | xargs)
./gradlew bootRun
```

Поднимается на `http://localhost:8920`.

### 3. Фронт

```bash
cd frontend
npm install
npm start
```

Открывается на `http://localhost:3000`, проксирует API-запросы на бэкенд
(см. `proxy` в `package.json`).

## API

| Метод | Путь                  | Тело                                          | Назначение                       |
|-------|-----------------------|-----------------------------------------------|----------------------------------|
| POST  | `/users/addUser`      | `{username, password}`                        | Регистрация                      |
| POST  | `/users/checkUser`    | `{username, password}`                        | Аутентификация                   |
| POST  | `/points/addPoint`    | `{username, password, xValue, yValue, rValue}`| Создать точку, посчитать попадание |
| POST  | `/points/getPoints`   | `{username, password}`                        | Список точек пользователя        |
| POST  | `/points/deletePoints`| `{username, password}`                        | Очистить точки пользователя      |

Координаты валидируются на бэке: `x ∈ [-5, 5]`, `y ∈ [-3, 5]`, `r ∈ [-5, 5]`.
Невалидный запрос → `400 {"result":"failure"}`.

## Известные упрощения

Это учебный проект, не production. Осознанно срезано:

- Аутентификация — логин/пароль на клиенте в `sessionStorage`, на бэке проверяются в
  каждом запросе. В реальном продукте — JWT или session-токен.
- Нет CSRF-защиты, нет rate limiting.
- Миграции схемы БД создаются руками (SQL выше). В проде был бы Flyway / Liquibase.
- На бэке есть только каркас под Junit, тесты не написаны.
