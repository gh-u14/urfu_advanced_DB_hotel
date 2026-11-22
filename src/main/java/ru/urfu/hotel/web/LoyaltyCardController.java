package ru.urfu.hotel.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.hotel.service.LoyaltyCardService;
import ru.urfu.hotel.web.dto.EntityMapper;
import ru.urfu.hotel.web.dto.LoyaltyCardRequest;
import ru.urfu.hotel.web.dto.LoyaltyCardResponse;

@RestController
@RequestMapping("/api/loyalty-cards")
public class LoyaltyCardController {

    private final LoyaltyCardService loyaltyCardService;

    public LoyaltyCardController(LoyaltyCardService loyaltyCardService) {
        this.loyaltyCardService = loyaltyCardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoyaltyCardResponse create(@Valid @RequestBody LoyaltyCardRequest request) {
        return EntityMapper.toLoyaltyCardResponse(
                loyaltyCardService.create(
                        request.cardNumber(),
                        request.points(),
                        request.level(),
                        request.guestId()
                )
        );
    }
}
