package ru.urfu.hotel.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.urfu.hotel.entity.LoyaltyLevel;

public record LoyaltyCardRequest(
        @NotBlank String cardNumber,
        @NotNull @Min(0) Integer points,
        @NotNull LoyaltyLevel level,
        @NotNull Long guestId
) {
}
