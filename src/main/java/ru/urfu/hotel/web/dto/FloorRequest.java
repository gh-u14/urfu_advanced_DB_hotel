package ru.urfu.hotel.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FloorRequest(
        @NotNull Integer number,
        @NotBlank String name
) {
}
