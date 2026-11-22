package ru.urfu.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.hotel.entity.Booking;
import ru.urfu.hotel.entity.BookingStatus;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStatus(BookingStatus status);
}
