# Hotel — Spring Boot + Hibernate + PostgreSQL

Отель: этажи, номера, гости, карты лояльности и бронирования

## Требования

- Java 17+
- Docker / Docker Compose
- Maven 3.9+

## Запуск

```bash
# 1. PostgreSQL
docker compose up -d

# 2. Приложение
mvn spring-boot:run
```

Приложение: `http://localhost:8080`  
БД: `localhost:5433`, database/user/password — `hotel` / `hotel` / `hotel`

После старта загружаются демо-данные (если таблицы пустые).

## Проверка пунктов задания

| Пункт | Как проверить |
|---|---|
| 1:N этаж — номер | `GET /api/floors/1` — этаж и список номеров; `POST /api/rooms` с `floorId` |
| N:M через бронь | `POST /api/bookings` с `guestId`, `roomId`, `checkIn`, `checkOut` |
| 1:1 гость — карта | `POST /api/loyalty-cards` с `guestId`; повтор для того же гостя → 400 |
| Запрос по имени метода | `GET /api/bookings?status=CONFIRMED` → `BookingRepository.findByStatus` |
| JPQL | `GET /api/rooms/cheaper-than?maxPrice=5000` → `RoomRepository.findByMaxPrice` |
| Native SQL | `GET /api/guests/by-email?email=ivan.petrov@example.com` → `GuestRepository.findByEmailNative` |
| `@Transactional` на сервисе | аннотации на методах `*Service`, не на repository/controller |
| Criteria API | `GET /api/rooms/search?floorNumber=2&maxPrice=10000` → `RoomService.search` |

### Примеры curl

```bash
# Этажи (1:N)
curl -s http://localhost:8080/api/floors/1 | jq

# Создание номера
curl -s -X POST http://localhost:8080/api/rooms \
  -H 'Content-Type: application/json' \
  -d '{"number":"102","roomType":"SINGLE","pricePerNight":2800,"capacity":1,"floorId":1}' | jq

# Criteria API
curl -s 'http://localhost:8080/api/rooms/search?floorNumber=2&roomType=SUITE' | jq

# JPQL
curl -s 'http://localhost:8080/api/rooms/cheaper-than?maxPrice=5000' | jq

# Native SQL
curl -s 'http://localhost:8080/api/guests/by-email?email=ivan.petrov@example.com' | jq

# Бронирования (имя метода)
curl -s 'http://localhost:8080/api/bookings?status=CONFIRMED' | jq

# Новая бронь (N:M через Booking)
curl -s -X POST http://localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"guestId":2,"roomId":2,"checkIn":"2026-12-01","checkOut":"2026-12-05","status":"CONFIRMED"}' | jq

# Карта лояльности (1:1) — у гостя 2 ещё нет карты
curl -s -X POST http://localhost:8080/api/loyalty-cards \
  -H 'Content-Type: application/json' \
  -d '{"cardNumber":"LC-2002","points":100,"level":"STANDARD","guestId":2}' | jq
```

## Где смотреть в коде

| Что | Класс / метод |
|---|---|
| 1:N | `Floor.rooms` (`mappedBy`), `Room.floor` (`@JoinColumn`) |
| 1:1 | `Guest.loyaltyCard` (`mappedBy`), `LoyaltyCard.guest` (`@JoinColumn`) |
| N:M через связку | `Booking.guest`, `Booking.room` + `checkIn` / `checkOut` / `status` |
| Derived query | `BookingRepository.findByStatus` |
| JPQL | `RoomRepository.findByMaxPrice` |
| Native SQL | `GuestRepository.findByEmailNative` |
| Criteria API | `RoomService.search` |
| Транзакции | `FloorService`, `RoomService`, `GuestService`, `LoyaltyCardService`, `BookingService` |
