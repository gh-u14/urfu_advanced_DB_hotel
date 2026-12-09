# Hotel — Spring Boot + Hibernate + PostgreSQL + Redis

Отель: этажи, номера, гости, карты лояльности и бронирования.
ДЗ 1 — JPA/PostgreSQL; ДЗ 2 — Redis (кэш, лимит, рейтинг).

## Требования

- Java 17+
- Docker / Docker Compose
- Maven 3.9+

## Запуск

```bash
# 1. PostgreSQL + Redis
docker compose up -d

# 2. Приложение
mvn spring-boot:run
```

- Приложение: `http://localhost:8080`
- PostgreSQL: `localhost:5433`, user/password/db — `hotel` / `hotel` / `hotel`
- Redis: `localhost:6379` (`docker exec -it hotel-redis redis-cli`)

После старта: демо-данные (если таблицы пустые) и пересборка рейтинга номеров из PostgreSQL.

## Таблица самопроверки ДЗ 2

| Пункт задания | Где в проекте |
|---|---|
| **1. Подключение** | `docker-compose.yml` — `redis:8.12`; `pom.xml` — `spring-boot-starter-data-redis`, `spring-boot-starter-cache`; `application.yml` — `spring.data.redis.*`, `spring.cache.type: redis` |
| **2. Кэш TTL 60 с** | `config/CacheConfig.java`; `RoomService.getRoom` (`@Cacheable`), `RoomService.updateRoom` (`@CacheEvict`); DTO — `web/dto/RoomCard.java`; REST — `GET/PUT /api/rooms/{id}` |
| **3. Лимит** | `RateLimiter.tryAcquire` (`SET NX EX` + `INCR`); `BookingService.create` — не более 3 броней/мин на номер; 429 — `RestExceptionHandler` |
| **4. Рейтинг Sorted Set** | `RoomRatingService` — `rebuildAll` при старте, `setPrice` (`ZADD`), `top` (`ZREVRANGE`), `rankOf` (`ZREVRANK`/`ZSCORE`); REST — `GET /api/ratings/rooms/top`, `GET /api/ratings/rooms/{id}` |
| **5. Демонстрация** | curl и `redis-cli` ниже |

## Ключи Redis

| Ключ | Тип | TTL | Смысл |
|---|---|---|---|
| `cache:rooms::<id>` | string (JSON) | 60 с | кэш карточки номера |
| `rate:booking:room:<id>` | string (число) | 60 с | лимит бронирований на номер |
| `rating:room:price` | sorted set | нет | рейтинг номеров по цене за сутки |

## Проверка ДЗ 2 (curl + redis-cli)

### 2. Кэш

```bash
curl -s http://localhost:8080/api/rooms/1   # в логе: «кэш пуст» + SELECT
curl -s http://localhost:8080/api/rooms/1   # без SELECT / без «кэш пуст»

docker exec -it hotel-redis redis-cli TTL 'cache:rooms::1'
docker exec -it hotel-redis redis-cli GET 'cache:rooms::1'

curl -s -X PUT http://localhost:8080/api/rooms/1 \
  -H 'Content-Type: application/json' \
  -d '{"roomType":"SINGLE","pricePerNight":2600,"capacity":1}'

curl -s http://localhost:8080/api/rooms/1   # снова SELECT (кэш сброшен)
```

### 3. Лимит бронирований (3 в минуту на номер)

```bash
# четыре раза подряд на один roomId — 4-й ответ HTTP 429
for i in 1 2 3 4; do
  curl -s -o /tmp/b.json -w "HTTP %{http_code}\n" -X POST http://localhost:8080/api/bookings \
    -H 'Content-Type: application/json' \
    -d "{\"guestId\":1,\"roomId\":1,\"checkIn\":\"2027-01-0$i\",\"checkOut\":\"2027-01-1$i\",\"status\":\"CONFIRMED\"}"
  cat /tmp/b.json; echo
done

docker exec -it hotel-redis redis-cli GET rate:booking:room:1
docker exec -it hotel-redis redis-cli TTL rate:booking:room:1
```

### 4. Рейтинг по цене

```bash
curl -s 'http://localhost:8080/api/ratings/rooms/top?limit=5'
curl -s http://localhost:8080/api/ratings/rooms/1

docker exec -it hotel-redis redis-cli ZREVRANGE rating:room:price 0 -1 WITHSCORES
```

После `FLUSHDB` рейтинг восстановится при перезапуске приложения (`RoomRatingService.rebuildAll`).

## Проверка ДЗ 1 (кратко)

| Пункт | Как проверить |
|---|---|
| 1:N этаж — номер | `GET /api/floors/1` |
| N:M через бронь | `POST /api/bookings` |
| 1:1 гость — карта | `POST /api/loyalty-cards` |
| Derived query | `GET /api/bookings?status=CONFIRMED` |
| JPQL | `GET /api/rooms/cheaper-than?maxPrice=5000` |
| Native SQL | `GET /api/guests/by-email?email=ivan.petrov@example.com` |
| Criteria API | `GET /api/rooms/search?floorNumber=2&maxPrice=10000` |
