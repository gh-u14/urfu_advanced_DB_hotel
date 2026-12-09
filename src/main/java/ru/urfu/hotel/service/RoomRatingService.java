package ru.urfu.hotel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.repository.RoomRepository;
import ru.urfu.hotel.web.dto.RoomRatingEntry;
import ru.urfu.hotel.web.dto.RoomRatingResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Пункт 4 ДЗ 2 — рейтинг номеров по цене за сутки (Sorted Set).
 * PostgreSQL — источник истины; Redis хранит только id и score.
 */
@Service
@Order(2)
public class RoomRatingService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RoomRatingService.class);

    public static final String PRICE_KEY = "rating:room:price";

    private final StringRedisTemplate redis;
    private final RoomRepository roomRepository;

    public RoomRatingService(StringRedisTemplate redis, RoomRepository roomRepository) {
        this.redis = redis;
        this.roomRepository = roomRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        rebuildAll();
    }

    public void rebuildAll() {
        redis.delete(PRICE_KEY);
        for (Room room : roomRepository.findAll()) {
            setPrice(room.getId(), room.getPricePerNight());
        }
        Long size = redis.opsForZSet().size(PRICE_KEY);
        log.info(">>> рейтинг номеров пересобран из PostgreSQL: {} записей", size == null ? 0 : size);
    }

    public void setPrice(Long roomId, BigDecimal pricePerNight) {
        redis.opsForZSet().add(PRICE_KEY, roomId.toString(), pricePerNight.doubleValue());
    }

    @Transactional(readOnly = true)
    public List<RoomRatingEntry> top(int limit) {
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redis.opsForZSet().reverseRangeWithScores(PRICE_KEY, 0, Math.max(limit, 1) - 1L);
        if (tuples == null || tuples.isEmpty()) {
            return List.of();
        }
        List<Long> ids = tuples.stream()
                .map(t -> Long.valueOf(t.getValue()))
                .toList();
        Map<Long, String> numbers = roomRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Room::getId, Room::getNumber));
        return tuples.stream()
                .map(t -> {
                    Long id = Long.valueOf(t.getValue());
                    return new RoomRatingEntry(id, numbers.get(id), t.getScore());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomRatingResponse rankOf(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Room not found: " + roomId));
        Double score = redis.opsForZSet().score(PRICE_KEY, roomId.toString());
        Long rank = redis.opsForZSet().reverseRank(PRICE_KEY, roomId.toString());
        return new RoomRatingResponse(
                roomId,
                room.getNumber(),
                score == null ? room.getPricePerNight().doubleValue() : score,
                rank == null ? null : rank + 1
        );
    }
}
