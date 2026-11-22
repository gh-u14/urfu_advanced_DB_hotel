package ru.urfu.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Floor;
import ru.urfu.hotel.repository.FloorRepository;

import java.util.List;

@Service
public class FloorService {

    private final FloorRepository floorRepository;

    public FloorService(FloorRepository floorRepository) {
        this.floorRepository = floorRepository;
    }

    @Transactional
    public Floor create(Integer number, String name) {
        if (floorRepository.existsByNumber(number)) {
            throw new BusinessException("Floor with number " + number + " already exists");
        }
        Floor floor = new Floor();
        floor.setNumber(number);
        floor.setName(name);
        return floorRepository.save(floor);
    }

    @Transactional(readOnly = true)
    public List<Floor> findAll() {
        return floorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Floor getById(Long id) {
        Floor floor = floorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Floor not found: " + id));
        floor.getRooms().forEach(room -> {
            room.getFloor().getId();
            room.getFloor().getNumber();
        });
        return floor;
    }
}
