package com.hotelbooking.Service;

import com.hotelbooking.entity.Reservation;
import com.hotelbooking.entity.Room;
import com.hotelbooking.repository.InMemoryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class ReservationService {

    private final InMemoryRepository repository;
    private final AgencyService agencyService; 

    public ReservationService(InMemoryRepository repository, AgencyService agencyService) {
        this.repository = repository;
        this.agencyService = agencyService;
    }

    public Reservation confirmReservation(
            String offerId,
            String agencyId,
            String mainPersonName,
            String creditCardInfo) {

        AgencyService.OfferInfo offerInfo = agencyService.parseOfferId(offerId);
        
        if (offerInfo == null) {
            throw new IllegalArgumentException("Invalid offer ID format.");
        }

        Room roomToBook = repository.findRoomById(offerInfo.getRoomId());
        
        if (roomToBook == null) {
            throw new IllegalArgumentException("Room not found.");
        }

        if (!repository.isRoomAvailable(roomToBook.getId(), offerInfo.getStartDate(), offerInfo.getEndDate())) {
            throw new IllegalArgumentException("Room is no longer available for the selected dates.");
        }
        
        double finalPrice = repository.getPriceForAgency(
                offerInfo.getAgencyId(), 
                roomToBook.getHotelId(), 
                roomToBook.getBasePrice()
        );
        
        String reference = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Reservation newReservation = new Reservation();
        newReservation.setReference(reference);
        newReservation.setHotelId(roomToBook.getHotelId());
        newReservation.setId(roomToBook.getId());
        newReservation.setAgencyId(offerInfo.getAgencyId());
        newReservation.setClientName(mainPersonName);
        newReservation.setTotalPrice(finalPrice);
        newReservation.setCheckInDate(offerInfo.getStartDate());
        newReservation.setCheckOutDate(offerInfo.getEndDate());
        newReservation.setStatus("CONFIRMED");
        newReservation.setEncryptedCreditCardInfo(creditCardInfo); 

        repository.addReservation(newReservation);
        
        return newReservation;
    }
}