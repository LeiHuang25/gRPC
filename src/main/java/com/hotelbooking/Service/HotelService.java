package com.hotelbooking.Service;

import com.hotelbooking.entity.Room;
import com.hotelbooking.repository.InMemoryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private final InMemoryRepository repository;

    public HotelService(InMemoryRepository repository) {
        this.repository = repository;
    }

    public List<Room> findAvailableOffersForAgency(
            String agencyId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            int numPeople) {
        
        
        return repository.findAllRooms().stream()
                .filter(Room::isAvailable) 
                .filter(room -> room.getNumberOfBeds() >= numPeople) 
                .filter(room -> repository.isRoomAvailable(room.getId(), checkInDate, checkOutDate)) 
                .map(room -> {
                    try {
                        Long hotelId = room.getHotelId();
                        Long agencyIdLong = Long.parseLong(agencyId);
                        
                        double agencyPrice = repository.getPriceForAgency(agencyIdLong, hotelId, room.getBasePrice());
                        room.setBasePrice(agencyPrice); 
                        return room;
                    } catch (NumberFormatException e) {
                        return room; 
                    }
                })
                .collect(Collectors.toList());
    }

    public Room getRoomByOfferId(String offerId) {
        return repository.findRoomByRoomId(offerId);
    }
}