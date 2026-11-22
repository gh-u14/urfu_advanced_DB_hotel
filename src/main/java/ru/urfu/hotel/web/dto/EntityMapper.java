package ru.urfu.hotel.web.dto;

import ru.urfu.hotel.entity.Booking;
import ru.urfu.hotel.entity.Floor;
import ru.urfu.hotel.entity.Guest;
import ru.urfu.hotel.entity.LoyaltyCard;
import ru.urfu.hotel.entity.Room;

import java.util.List;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static FloorResponse toFloorResponse(Floor floor) {
        return new FloorResponse(floor.getId(), floor.getNumber(), floor.getName());
    }

    public static FloorDetailResponse toFloorDetailResponse(Floor floor) {
        List<RoomResponse> rooms = floor.getRooms().stream()
                .map(EntityMapper::toRoomResponse)
                .toList();
        return new FloorDetailResponse(floor.getId(), floor.getNumber(), floor.getName(), rooms);
    }

    public static RoomResponse toRoomResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getNumber(),
                room.getRoomType(),
                room.getPricePerNight(),
                room.getCapacity(),
                room.getFloor().getId(),
                room.getFloor().getNumber()
        );
    }

    public static GuestResponse toGuestResponse(Guest guest) {
        Long cardId = guest.getLoyaltyCard() != null ? guest.getLoyaltyCard().getId() : null;
        return new GuestResponse(
                guest.getId(),
                guest.getFullName(),
                guest.getEmail(),
                guest.getPhone(),
                cardId
        );
    }

    public static LoyaltyCardResponse toLoyaltyCardResponse(LoyaltyCard card) {
        return new LoyaltyCardResponse(
                card.getId(),
                card.getCardNumber(),
                card.getPoints(),
                card.getLevel(),
                card.getGuest().getId()
        );
    }

    public static BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getGuest().getId(),
                booking.getRoom().getId(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getStatus()
        );
    }
}
