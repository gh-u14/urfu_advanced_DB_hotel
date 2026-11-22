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
import ru.urfu.hotel.service.GuestService;
import ru.urfu.hotel.web.dto.EntityMapper;
import ru.urfu.hotel.web.dto.GuestRequest;
import ru.urfu.hotel.web.dto.GuestResponse;

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuestResponse create(@Valid @RequestBody GuestRequest request) {
        return EntityMapper.toGuestResponse(
                guestService.create(request.fullName(), request.email(), request.phone())
        );
    }

    @GetMapping("/by-email")
    public GuestResponse findByEmail(@RequestParam String email) {
        return EntityMapper.toGuestResponse(guestService.findByEmailNative(email));
    }
}
