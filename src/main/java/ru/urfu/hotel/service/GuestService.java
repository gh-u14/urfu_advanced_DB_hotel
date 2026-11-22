package ru.urfu.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Guest;
import ru.urfu.hotel.repository.GuestRepository;

@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Transactional
    public Guest create(String fullName, String email, String phone) {
        if (guestRepository.existsByEmail(email)) {
            throw new BusinessException("Guest with email " + email + " already exists");
        }
        Guest guest = new Guest();
        guest.setFullName(fullName);
        guest.setEmail(email);
        guest.setPhone(phone);
        return guestRepository.save(guest);
    }

    @Transactional(readOnly = true)
    public Guest findByEmailNative(String email) {
        Guest guest = guestRepository.findByEmailNative(email)
                .orElseThrow(() -> new NotFoundException("Guest not found by email: " + email));
        if (guest.getLoyaltyCard() != null) {
            guest.getLoyaltyCard().getId();
        }
        return guest;
    }

    @Transactional(readOnly = true)
    public Guest getById(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Guest not found: " + id));
    }
}
