package ru.urfu.hotel.web.dto;

public record GuestResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Long loyaltyCardId
) {
}
