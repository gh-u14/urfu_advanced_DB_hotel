package ru.urfu.hotel.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Floor;
import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.entity.RoomType;
import ru.urfu.hotel.repository.FloorRepository;
import ru.urfu.hotel.repository.RoomRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final FloorRepository floorRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public RoomService(RoomRepository roomRepository, FloorRepository floorRepository) {
        this.roomRepository = roomRepository;
        this.floorRepository = floorRepository;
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
        return saved;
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
