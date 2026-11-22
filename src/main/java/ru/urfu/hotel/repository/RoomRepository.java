package ru.urfu.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.urfu.hotel.entity.Room;

import java.math.BigDecimal;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByNumber(String number);

    @Query("select r from Room r where r.pricePerNight <= :maxPrice")
    List<Room> findByMaxPrice(@Param("maxPrice") BigDecimal maxPrice);
}
