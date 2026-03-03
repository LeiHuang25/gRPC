package com.hotelbooking.Service;

import com.hotelbooking.entity.*;
import com.hotelbooking.repository.InMemoryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class AgencyService {
    
    private final InMemoryRepository repository;
    
    private final Map<Long, AgencyCredentials> agencyCredentials = new HashMap<>();
    
    public AgencyService(InMemoryRepository repository) {
        this.repository = repository;
        initAgencyCredentials();
    }
    
    //
    private void initAgencyCredentials() {
        agencyCredentials.put(4001L, new AgencyCredentials("travelagency", "agency123", "Agence Soleil")); 
        agencyCredentials.put(4002L, new AgencyCredentials("happytravel", "happytravel123", "Voyage Joyeux"));
        agencyCredentials.put(4003L, new AgencyCredentials("globaltour", "globaltour123", "Tour Mondial"));
    }
    // --- Authentication and Validation Methods ---

    public boolean validateAgencyByIdAndPassword(Long agencyId, String password) {
        AgencyCredentials creds = agencyCredentials.get(agencyId);
        if (creds == null) return false;
        
        if (agencyId.equals(4001L)) {
             User agencyUser = repository.findUserByUsername(creds.login);
             return agencyUser != null && repository.matchesPassword(password, agencyUser.getPassword());
        }
        
        return password.equals(creds.password);
    }

    public boolean validateAgencyCredentials(Long agencyId, String login, String password) {
        AgencyCredentials creds = agencyCredentials.get(agencyId);
        if (creds == null || !login.equals(creds.login)) return false;

        if (agencyId.equals(4001L)) {
             User agencyUser = repository.findUserByUsername(creds.login);
             return agencyUser != null && repository.matchesPassword(password, agencyUser.getPassword());
        }
        
        return password.equals(creds.password);
    }
    
    // --- Core Business Logic Helpers ---
    
    public double calculateAgencyPrice(Long agencyId, Long hotelId, double basePrice) {
        return repository.getPriceForAgency(agencyId, hotelId, basePrice);
    }
    
    public static class OfferInfo {
        private Long agencyId;
        private Long hotelId;
        private Long roomId;
        private LocalDate startDate;
        private LocalDate endDate;
        
        // Getters and Setters 
        public Long getAgencyId() { return agencyId; }
        public void setAgencyId(Long agencyId) { this.agencyId = agencyId; }
        public Long getHotelId() { return hotelId; }
        public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
        public Long getRoomId() { return roomId; }
        public void setRoomId(Long roomId) { this.roomId = roomId; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    }

    public OfferInfo parseOfferId(String offerId) {
    	if (offerId == null || !offerId.startsWith("OFFER_")) {
            return null; 
        }
        try {
            String[] parts = offerId.split("_");
            if (parts.length < 6) return null;
            
            OfferInfo info = new OfferInfo();
            info.setAgencyId(Long.parseLong(parts[1]));
            info.setHotelId(Long.parseLong(parts[2]));
            info.setRoomId(Long.parseLong(parts[3]));
            info.setStartDate(LocalDate.parse(parts[4]));
            info.setEndDate(LocalDate.parse(parts[5]));
            
            return info;
        } catch (Exception e) {
            return null;
        }
    }
    
    public boolean isOfferValid(OfferInfo offerInfo) {
        // if (offerInfo.getStartDate().isBefore(LocalDate.now())) {
        //    return false;
        // }
        
        return repository.isRoomAvailable(offerInfo.getRoomId(), 
                                        offerInfo.getStartDate(), 
                                        offerInfo.getEndDate());
    }
    
    // --- Internal Class (Used for Hardcoded Credentials) ---
    private static class AgencyCredentials {
        String login;
        String password;
        String displayName;
        
        AgencyCredentials(String login, String password, String displayName) {
            this.login = login;
            this.password = password;
            this.displayName = displayName;
        }
    }
}