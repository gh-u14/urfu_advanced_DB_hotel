package ru.urfu.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Booking;
import ru.urfu.hotel.entity.BookingStatus;
import ru.urfu.hotel.entity.Guest;
import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.repository.BookingRepository;
import ru.urfu.hotel.repository.GuestRepository;
import ru.urfu.hotel.repository.RoomRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    private static final int BOOKINGS_PER_MINUTE_PER_ROOM = 3;
    private static final Duration RATE_WINDOW = Duration.ofSeconds(60);

    private final BookingRepository bookingRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;
    private final RateLimiter rateLimiter;

    public BookingService(BookingRepository bookingRepository,
                          GuestRepository guestRepository,
                          RoomRepository roomRepository,
                          RateLimiter rateLimiter) {
        this.bookingRepository = bookingRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
        this.rateLimiter = rateLimiter;
    }

    @Transactional
    public Booking create(Long guestId, Long roomId, LocalDate checkIn,
                          LocalDate checkOut, BookingStatus status) {
        if (checkOut == null || checkIn == null || !checkOut.isAfter(checkIn)) {
            throw new BusinessException("checkOut must be after checkIn");
        }
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new NotFoundException("Guest not found: " + guestId));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Room not found: " + roomId));

        if (!rateLimiter.tryAcquire("booking:room:" + roomId, BOOKINGS_PER_MINUTE_PER_ROOM, RATE_WINDOW)) {
            throw new RateLimitExceededException(
                    "Слишком много бронирований для номера " + roomId
                            + ": не более " + BOOKINGS_PER_MINUTE_PER_ROOM + " в минуту"
            );
        }

        Booking booking = new Booking();
        booking.setGuest(guest);
        booking.setRoom(room);
        booking.setCheckIn(checkIn);
        booking.setCheckOut(checkOut);
        booking.setStatus(status != null ? status : BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);
        initializeAssociations(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Booking> findByStatus(BookingStatus status) {
        List<Booking> bookings = bookingRepository.findByStatus(status);
        bookings.forEach(this::initializeAssociations);
        return bookings;
    }

    private void initializeAssociations(Booking booking) {
        booking.getGuest().getId();
        booking.getRoom().getId();
    }
}
