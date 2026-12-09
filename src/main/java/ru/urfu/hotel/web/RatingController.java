package ru.urfu.hotel.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.hotel.service.RoomRatingService;
import ru.urfu.hotel.web.dto.RoomRatingEntry;
import ru.urfu.hotel.web.dto.RoomRatingResponse;

import java.util.List;

@RestController
@RequestMapping("/api/ratings/rooms")
public class RatingController {

    private final RoomRatingService roomRatingService;

    public RatingController(RoomRatingService roomRatingService) {
        this.roomRatingService = roomRatingService;
    }

    @GetMapping("/top")
    public List<RoomRatingEntry> top(@RequestParam(defaultValue = "5") int limit) {
        return roomRatingService.top(limit);
    }

    @GetMapping("/{id}")
    public RoomRatingResponse rankOf(@PathVariable Long id) {
        return roomRatingService.rankOf(id);
    }
}
