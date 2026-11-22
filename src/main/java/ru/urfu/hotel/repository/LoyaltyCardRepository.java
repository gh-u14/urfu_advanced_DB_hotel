package ru.urfu.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.hotel.entity.LoyaltyCard;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, Long> {

    boolean existsByCardNumber(String cardNumber);

    boolean existsByGuestId(Long guestId);
}
