# Food Delivery REST API

Spring Boot REST API для учёта заказов доставки еды.

---

## Запуск в Docker

### Предварительные требования
- Docker Desktop (или Docker Engine + Docker Compose)

### Команды

```bash
# 1. Клонировать / перейти в папку проекта
cd food-delivery

# 2. Собрать образ и запустить все сервисы
docker-compose up --build

# Запуск в фоне
docker-compose up --build -d

# 3. Остановить
docker-compose down

# Остановить и удалить тома (данные БД тоже удалятся)
docker-compose down -v
```

После запуска API доступно на `http://localhost:8080`

### Параметры подключения к MySQL
| Параметр | Значение |
|----------|----------|
| Host | localhost:3306 |
| Database | food_delivery |
| User | root |
| Password | rootPass123 |

---

## Аутентификация

API использует JWT Bearer токены.

### Регистрация
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "name": "Иван Иванов",
  "phone": "+375331234567"
}
```

### Вход
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

Ответ содержит `token`. Используйте его в заголовке:
```
Authorization: Bearer <token>
```

---

## Endpoint'ы выборки данных

### 1. Список активных ресторанов (публичный)
```
GET /api/restaurants?page=0&size=10
```

### 2. Ресторан по ID (публичный)
```
GET /api/restaurants/{id}
```

### 3. Рестораны по типу кухни (публичный)
```
GET /api/restaurants/cuisine/Japanese
```

### 4. Топ ресторанов по рейтингу (публичный)
```
GET /api/restaurants/top?minRating=4.5
```

### 5. Меню ресторана (публичный)
```
GET /api/menu/restaurant/{restaurantId}
```

### 6. Меню по категории (публичный)
```
GET /api/menu/restaurant/{restaurantId}/category/Pizza
```

### 7. Мои заказы (авторизован)
```
GET /api/orders/my?page=0&size=10
Authorization: Bearer <token>
```

### 8. Конкретный мой заказ (авторизован)
```
GET /api/orders/my/{id}
Authorization: Bearer <token>
```

### 9. Заказы по статусу (только ADMIN)
```
GET /api/orders/status/PENDING
Authorization: Bearer <admin_token>
```

### 10. Заказы ресторана (только ADMIN)
```
GET /api/orders/restaurant/{restaurantId}
Authorization: Bearer <admin_token>
```

### 11. Заказы за период (только ADMIN)
```
GET /api/orders/period?from=2024-01-01T00:00:00&to=2024-12-31T23:59:59
Authorization: Bearer <admin_token>
```

---

## Создание заказа

```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "restaurantId": 1,
  "deliveryAddress": "ул. Ленина, д. 1",
  "comment": "Без лука",
  "items": [
    { "menuItemId": 1, "quantity": 2 },
    { "menuItemId": 3, "quantity": 1 }
  ]
}
```

---

## Сущности (Entity)

| Сущность | Описание |
|----------|----------|
| `User` | Пользователь (роли: USER, ADMIN) |
| `Restaurant` | Ресторан (кухня, рейтинг, адрес) |
| `MenuItem` | Позиция меню (категория, цена) |
| `Order` | Заказ (статус, адрес доставки) |
| `OrderItem` | Строка заказа (позиция + количество + цена на момент заказа) |

### Аудит (все сущности)
Каждая сущность автоматически заполняет:
- `created_at` — дата создания
- `updated_at` — дата последнего изменения  
- `created_by` — email пользователя, создавшего запись
- `updated_by` — email пользователя, изменившего запись

---

## Статусы заказа

```
PENDING → CONFIRMED → PREPARING → DELIVERING → DELIVERED
                                              ↓
                                          CANCELLED (из PENDING или CONFIRMED)
```

---

## Известные проблемы и их решения

### JWT двойное Base64-кодирование
В `JwtService.init()` секрет декодируется из Base64 **один раз** через
`Base64.getDecoder().decode(secret)`, получая сырые байты для ключа HMAC.
Это исключает появление пробелов из-за паддинга при двойном декодировании.

### BCrypt $2b$ vs $2a$
Spring Security `BCryptPasswordEncoder` всегда генерирует хэши с префиксом `$2a$`
и их же верифицирует — проблема отсутствует при регистрации через API.

Если нужно импортировать хэши из Python-bcrypt (префикс `$2b$`), замените bean
`passwordEncoder()` в `SecurityConfig` на:
```java
return new BCryptPasswordEncoder() {
    public boolean matches(CharSequence raw, String encoded) {
        return super.matches(raw, encoded.replace("$2b$", "$2a$"));
    }
};
```
