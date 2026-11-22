package ru.urfu.hotel.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.hotel.entity.BookingStatus;
import ru.urfu.hotel.service.BookingService;
import ru.urfu.hotel.web.dto.BookingRequest;
import ru.urfu.hotel.web.dto.BookingResponse;
import ru.urfu.hotel.web.dto.EntityMapper;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest request) {
        return EntityMapper.toBookingResponse(
                bookingService.create(
                        request.guestId(),
                        request.roomId(),
                        request.checkIn(),
                        request.checkOut(),
                        request.status()
                )
        );
    }

    @GetMapping
    public List<BookingResponse> findByStatus(@RequestParam BookingStatus status) {
        return bookingService.findByStatus(status).stream()
                .map(EntityMapper::toBookingResponse)
                .toList();
    }
}
