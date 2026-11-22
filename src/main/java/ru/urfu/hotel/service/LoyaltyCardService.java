package ru.urfu.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Guest;
import ru.urfu.hotel.entity.LoyaltyCard;
import ru.urfu.hotel.entity.LoyaltyLevel;
import ru.urfu.hotel.repository.GuestRepository;
import ru.urfu.hotel.repository.LoyaltyCardRepository;

@Service
public class LoyaltyCardService {

    private final LoyaltyCardRepository loyaltyCardRepository;
    private final GuestRepository guestRepository;

    public LoyaltyCardService(LoyaltyCardRepository loyaltyCardRepository,
                              GuestRepository guestRepository) {
        this.loyaltyCardRepository = loyaltyCardRepository;
        this.guestRepository = guestRepository;
    }

    @Transactional
    public LoyaltyCard create(String cardNumber, Integer points, LoyaltyLevel level, Long guestId) {
        if (loyaltyCardRepository.existsByCardNumber(cardNumber)) {
            throw new BusinessException("Loyalty card with number " + cardNumber + " already exists");
        }
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new NotFoundException("Guest not found: " + guestId));
        if (loyaltyCardRepository.existsByGuestId(guestId)) {
            throw new BusinessException("Guest " + guestId + " already has a loyalty card");
        }

        LoyaltyCard card = new LoyaltyCard();
        card.setCardNumber(cardNumber);
        card.setPoints(points);
        card.setLevel(level);
        card.setGuest(guest);
        LoyaltyCard saved = loyaltyCardRepository.save(card);
        guest.setLoyaltyCard(saved);
        saved.getGuest().getId();
        return saved;
    }
}
