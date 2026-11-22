package ru.urfu.hotel.web.dto;

import ru.urfu.hotel.entity.LoyaltyLevel;

public record LoyaltyCardResponse(
        Long id,
        String cardNumber,
        Integer points,
        LoyaltyLevel level,
        Long guestId
) {
}
