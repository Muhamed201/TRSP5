# Контрольная работа №5 — Task Manager API

REST API + WebSocket чат на Spring Boot 4 (Java 17).

## Структура проекта

```
src/main/java/org/example/trsp5/
├── Trsp5Application.java          — точка входа
├── config/
│   ├── WebMvcConfig.java          — конфигурация MVC (резолверы, интерцепторы)
│   └── WebSocketConfig.java       — конфигурация WebSocket
├── model/
│   ├── Task.java                  — сущность задачи
│   └── User.java                  — модель пользователя
├── dto/                           — Data Transfer Objects
├── storage/
│   └── TaskStorage.java           — in-memory хранилище задач
├── resolver/
│   ├── CurrentUser.java           — аннотация @CurrentUser
│   └── CurrentUserResolver.java   — резолвер текущего пользователя из заголовков
├── interceptor/
│   └── AdminInterceptor.java      — проверка роли admin
├── exception/
│   └── GlobalExceptionHandler.java — обработка ошибок валидации
├── controller/
│   ├── TaskController.java        — /tasks (CRUD)
│   ├── UserController.java        — /users
│   ├── AdminController.java       — /admin
│   ├── HealthController.java      — /health
│   └── RoomController.java        — /rooms
└── websocket/
    ├── RoomManager.java           — управление WebSocket-комнатами
    └── ChatWebSocketHandler.java  — обработчик WebSocket-соединений
```

## Запуск локально

```bash
# Клонировать репозиторий
git clone <url>
cd trsp5

# Запуск приложения
./gradlew bootRun

# Приложение доступно по адресу http://localhost:8084
```

## Запуск тестов

```bash
./gradlew test
```

## Запуск в Docker

```bash
docker compose up --build
```

Приложение будет доступно по адресу `http://localhost:8084`.

### Проверка:

```bash
# Health check
curl http://localhost:8084/health

# Получение списка задач (пустой)
curl http://localhost:8084/tasks -H "X-User-Id: 10"

# Создание задачи
curl -X POST http://localhost:8084/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 10" \
  -d '{"title": "Test task", "status": "todo", "priority": 3}'
```

## API Документация (Swagger UI)

После запуска доступна по адресу:

- http://localhost:8084/swagger-ui.html (локально)
- http://localhost:8084/swagger-ui.html (Docker)

## Маршруты

### Tasks (`/tasks`)
| Метод | Маршрут | Описание |
|-------|---------|----------|
| POST | `/tasks` | Создание задачи |
| GET | `/tasks` | Список задач текущего пользователя |
| GET | `/tasks/{task_id}` | Получение одной задачи |
| PATCH | `/tasks/{task_id}/status` | Изменение статуса |
| DELETE | `/tasks/{task_id}` | Удаление задачи |

### Users (`/users`)
| Метод | Маршрут | Описание |
|-------|---------|----------|
| GET | `/users/me` | Текущий пользователь |
| GET | `/users/{user_id}` | Информация о пользователе |

### Admin (`/admin`)
| Метод | Маршрут | Описание |
|-------|---------|----------|
| GET | `/admin/stats` | Статистика по задачам |
| DELETE | `/admin/tasks/{task_id}` | Удаление любой задачи |

### WebSocket
| Маршрут | Описание |
|---------|----------|
| `ws://host/ws/rooms/{room_id}?username=alice` | Подключение к чат-комнате |

### Health
| Метод | Маршрут | Описание |
|-------|---------|----------|
| GET | `/health` | Проверка состояния |

## Авторизация

Используются заголовки:
- `X-User-Id: 10` — ID пользователя (обязательно)
- `X-User-Role: admin` — роль пользователя (по умолчанию `user`)
