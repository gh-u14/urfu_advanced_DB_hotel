package ru.urfu.hotel.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.hotel.service.FloorService;
import ru.urfu.hotel.web.dto.EntityMapper;
import ru.urfu.hotel.web.dto.FloorDetailResponse;
import ru.urfu.hotel.web.dto.FloorRequest;
import ru.urfu.hotel.web.dto.FloorResponse;

import java.util.List;

@RestController
@RequestMapping("/api/floors")
public class FloorController {

    private final FloorService floorService;

    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FloorResponse create(@Valid @RequestBody FloorRequest request) {
        return EntityMapper.toFloorResponse(
                floorService.create(request.number(), request.name())
        );
    }

    @GetMapping
    public List<FloorResponse> findAll() {
        return floorService.findAll().stream()
                .map(EntityMapper::toFloorResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public FloorDetailResponse getById(@PathVariable Long id) {
        return EntityMapper.toFloorDetailResponse(floorService.getById(id));
    }
}
