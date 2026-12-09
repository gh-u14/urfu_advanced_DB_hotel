package ru.urfu.hotel.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.hotel.entity.RoomType;
import ru.urfu.hotel.service.RoomService;
import ru.urfu.hotel.web.dto.EntityMapper;
import ru.urfu.hotel.web.dto.RoomCard;
import ru.urfu.hotel.web.dto.RoomRequest;
import ru.urfu.hotel.web.dto.RoomResponse;
import ru.urfu.hotel.web.dto.RoomUpdateRequest;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return EntityMapper.toRoomResponse(
                roomService.create(
                        request.number(),
                        request.roomType(),
                        request.pricePerNight(),
                        request.capacity(),
                        request.floorId()
                )
        );
    }

    @GetMapping("/search")
    public List<RoomResponse> search(
            @RequestParam(required = false) Integer floorNumber,
            @RequestParam(required = false) RoomType roomType,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer minCapacity
    ) {
        return roomService.search(floorNumber, roomType, maxPrice, minCapacity).stream()
                .map(EntityMapper::toRoomResponse)
                .toList();
    }

    @GetMapping("/cheaper-than")
    public List<RoomResponse> cheaperThan(@RequestParam BigDecimal maxPrice) {
        return roomService.findCheaperThan(maxPrice).stream()
                .map(EntityMapper::toRoomResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public RoomCard getById(@PathVariable Long id) {
        return roomService.getRoom(id);
    }

    @PutMapping("/{id}")
    public RoomCard update(@PathVariable Long id, @Valid @RequestBody RoomUpdateRequest request) {
        return roomService.updateRoom(
                id,
                request.roomType(),
                request.pricePerNight(),
                request.capacity()
        );
    }
}
