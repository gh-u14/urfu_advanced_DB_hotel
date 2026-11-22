package ru.urfu.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.urfu.hotel.entity.Guest;

import java.util.Optional;

public interface GuestRepository extends JpaRepository<Guest, Long> {

    boolean existsByEmail(String email);

    @Query(value = "select * from guests where email = :email", nativeQuery = true)
    Optional<Guest> findByEmailNative(@Param("email") String email);
}
