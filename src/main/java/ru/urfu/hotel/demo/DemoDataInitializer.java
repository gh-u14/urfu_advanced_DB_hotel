package ru.urfu.hotel.demo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.hotel.entity.Booking;
import ru.urfu.hotel.entity.BookingStatus;
import ru.urfu.hotel.entity.Floor;
import ru.urfu.hotel.entity.Guest;
import ru.urfu.hotel.entity.LoyaltyCard;
import ru.urfu.hotel.entity.LoyaltyLevel;
import ru.urfu.hotel.entity.Room;
import ru.urfu.hotel.entity.RoomType;
import ru.urfu.hotel.repository.BookingRepository;
import ru.urfu.hotel.repository.FloorRepository;
import ru.urfu.hotel.repository.GuestRepository;
import ru.urfu.hotel.repository.LoyaltyCardRepository;
import ru.urfu.hotel.repository.RoomRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Order(1)
public class DemoDataInitializer implements ApplicationRunner {

    private final FloorRepository floorRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final BookingRepository bookingRepository;

    public DemoDataInitializer(FloorRepository floorRepository,
                               RoomRepository roomRepository,
                               GuestRepository guestRepository,
                               LoyaltyCardRepository loyaltyCardRepository,
                               BookingRepository bookingRepository) {
        this.floorRepository = floorRepository;
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.loyaltyCardRepository = loyaltyCardRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (floorRepository.count() > 0) {
            return;
        }

        Floor floor1 = new Floor();
        floor1.setNumber(1);
        floor1.setName("1 этаж");
        floor1 = floorRepository.save(floor1);

        Floor floor2 = new Floor();
        floor2.setNumber(2);
        floor2.setName("2 этаж");
        floor2 = floorRepository.save(floor2);

        Room room101 = new Room();
        room101.setNumber("101");
        room101.setRoomType(RoomType.SINGLE);
        room101.setPricePerNight(new BigDecimal("2500.00"));
        room101.setCapacity(1);
        room101.setFloor(floor1);
        room101 = roomRepository.save(room101);

        Room room201 = new Room();
        room201.setNumber("201");
        room201.setRoomType(RoomType.DOUBLE);
        room201.setPricePerNight(new BigDecimal("4500.00"));
        room201.setCapacity(2);
        room201.setFloor(floor2);
        roomRepository.save(room201);

        Room room202 = new Room();
        room202.setNumber("202");
        room202.setRoomType(RoomType.SUITE);
        room202.setPricePerNight(new BigDecimal("9000.00"));
        room202.setCapacity(4);
        room202.setFloor(floor2);
        roomRepository.save(room202);

        Guest guest1 = new Guest();
        guest1.setFullName("Иван Петров");
        guest1.setEmail("ivan.petrov@example.com");
        guest1.setPhone("+79001112233");
        guest1 = guestRepository.save(guest1);

        Guest guest2 = new Guest();
        guest2.setFullName("Анна Сидорова");
        guest2.setEmail("anna.sidorova@example.com");
        guest2.setPhone("+79004445566");
        guestRepository.save(guest2);

        LoyaltyCard card = new LoyaltyCard();
        card.setCardNumber("LC-1001");
        card.setPoints(1200);
        card.setLevel(LoyaltyLevel.SILVER);
        card.setGuest(guest1);
        loyaltyCardRepository.save(card);

        Booking booking = new Booking();
        booking.setGuest(guest1);
        booking.setRoom(room101);
        booking.setCheckIn(LocalDate.now().plusDays(1));
        booking.setCheckOut(LocalDate.now().plusDays(3));
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
    }
}
