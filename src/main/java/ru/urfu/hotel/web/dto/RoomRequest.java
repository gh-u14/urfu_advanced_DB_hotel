package ru.urfu.hotel.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.urfu.hotel.entity.RoomType;

import java.math.BigDecimal;

public record RoomRequest(
        @NotBlank String number,
        @NotNull RoomType roomType,
        @NotNull @DecimalMin("0.0") BigDecimal pricePerNight,
        @NotNull @Min(1) Integer capacity,
        @NotNull Long floorId
) {
}
