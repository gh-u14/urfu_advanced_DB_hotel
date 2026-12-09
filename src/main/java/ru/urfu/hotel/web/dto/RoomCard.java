package ru.urfu.hotel.web.dto;

import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.entity.RoomType;

import java.math.BigDecimal;

/**
 * Карточка номера для REST и Redis-кэша.
 * Обычный класс (не record): GenericJackson2JsonRedisSerializer нужен no-args + setters.
 */
public class RoomCard {

    private Long id;
    private String number;
    private RoomType roomType;
    private BigDecimal pricePerNight;
    private Integer capacity;
    private Long floorId;
    private Integer floorNumber;

    public RoomCard() {
    }

    public RoomCard(Long id, String number, RoomType roomType, BigDecimal pricePerNight,
                    Integer capacity, Long floorId, Integer floorNumber) {
        this.id = id;
        this.number = number;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.floorId = floorId;
        this.floorNumber = floorNumber;
    }

    public static RoomCard from(Room room) {
        return new RoomCard(
                room.getId(),
                room.getNumber(),
                room.getRoomType(),
                room.getPricePerNight(),
                room.getCapacity(),
                room.getFloor().getId(),
                room.getFloor().getNumber()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getFloorId() {
        return floorId;
    }

    public void setFloorId(Long floorId) {
        this.floorId = floorId;
    }

    public Integer getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(Integer floorNumber) {
        this.floorNumber = floorNumber;
    }
}
