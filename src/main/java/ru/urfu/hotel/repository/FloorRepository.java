package ru.urfu.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.hotel.entity.Floor;

import java.util.Optional;

public interface FloorRepository extends JpaRepository<Floor, Long> {

    Optional<Floor> findByNumber(Integer number);

    boolean existsByNumber(Integer number);
}
