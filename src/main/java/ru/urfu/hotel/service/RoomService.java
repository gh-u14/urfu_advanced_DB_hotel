package ru.urfu.hotel.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Floor;
import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.entity.RoomType;
import ru.urfu.hotel.repository.FloorRepository;
import ru.urfu.hotel.repository.RoomRepository;
import ru.urfu.hotel.web.dto.RoomCard;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    private final RoomRepository roomRepository;
    private final FloorRepository floorRepository;
    private final RoomRatingService roomRatingService;

    @PersistenceContext
    private EntityManager entityManager;

    public RoomService(RoomRepository roomRepository,
                       FloorRepository floorRepository,
                       RoomRatingService roomRatingService) {
        this.roomRepository = roomRepository;
        this.floorRepository = floorRepository;
        this.roomRatingService = roomRatingService;
    }

    @Transactional
    public Room create(String number, RoomType roomType, BigDecimal pricePerNight,
                       Integer capacity, Long floorId) {
        if (roomRepository.existsByNumber(number)) {
            throw new BusinessException("Room with number " + number + " already exists");
        }
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new NotFoundException("Floor not found: " + floorId));

        Room room = new Room();
        room.setNumber(number);
        room.setRoomType(roomType);
        room.setPricePerNight(pricePerNight);
        room.setCapacity(capacity);
        room.setFloor(floor);
        Room saved = roomRepository.save(room);
        initializeFloor(saved);
        roomRatingService.setPrice(saved.getId(), saved.getPricePerNight());
        return saved;
    }

    @Cacheable("rooms")
    @Transactional(readOnly = true)
    public RoomCard getRoom(Long id) {
        log.info(">>> кэш пуст: читаю номер {} из PostgreSQL", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));
        initializeFloor(room);
        return RoomCard.from(room);
    }

    @CacheEvict(cacheNames = "rooms", key = "#id")
    @Transactional
    public RoomCard updateRoom(Long id, RoomType roomType, BigDecimal pricePerNight, Integer capacity) {
        log.info(">>> обновляю номер {} в PostgreSQL, удаляю из кэша и обновляю рейтинг", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));
        room.setRoomType(roomType);
        room.setPricePerNight(pricePerNight);
        room.setCapacity(capacity);
        initializeFloor(room);
        roomRatingService.setPrice(room.getId(), room.getPricePerNight());
        return RoomCard.from(room);
    }

    @Transactional(readOnly = true)
    public List<Room> findCheaperThan(BigDecimal maxPrice) {
        List<Room> rooms = roomRepository.findByMaxPrice(maxPrice);
        rooms.forEach(this::initializeFloor);
        return rooms;
    }

    @Transactional(readOnly = true)
    public List<Room> search(Integer floorNumber, RoomType roomType,
                             BigDecimal maxPrice, Integer minCapacity) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Room> query = cb.createQuery(Room.class);
        Root<Room> root = query.from(Room.class);

        List<Predicate> predicates = new ArrayList<>();

        if (floorNumber != null) {
            Join<Room, Floor> floorJoin = root.join("floor");
            predicates.add(cb.equal(floorJoin.get("number"), floorNumber));
        }
        if (roomType != null) {
            predicates.add(cb.equal(root.get("roomType"), roomType));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("pricePerNight"), maxPrice));
        }
        if (minCapacity != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("capacity"), minCapacity));
        }

        query.select(root);
        if (!predicates.isEmpty()) {
            query.where(predicates.toArray(Predicate[]::new));
        }

        List<Room> rooms = entityManager.createQuery(query).getResultList();
        rooms.forEach(this::initializeFloor);
        return rooms;
    }

    private void initializeFloor(Room room) {
        room.getFloor().getId();
        room.getFloor().getNumber();
    }
}
