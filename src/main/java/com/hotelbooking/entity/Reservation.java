package com.hotelbooking.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class Reservation {
    private String reference;
    private Long hotelId;
    private Long Id;
    private Long clientId;
    private Long agencyId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private Double totalPrice;
    private String status; 
    private String clientName;
    private String clientPhone;
    private String clientEmail;
    private LocalDate createdAt = LocalDate.now(); 
    
    private String encryptedCreditCardInfo;
    private String creditCardHolder;
    
    private String clientInfo;        
    private String paymentInfo;       
    private String specialRequests;   
    private String creditCardLastFour;
    private String creditCardExpiry;
    private String billingAddress;    
    
    public Reservation(String reference, Long hotelId, Long Id, Long agencyId,
                       String clientName, Double totalPrice, LocalDate createdAt) {
        this.reference = reference;
        this.hotelId = hotelId;
        this.Id = Id;
        this.agencyId = agencyId;
        this.clientName = clientName;
        this.totalPrice = totalPrice;
        this.status = "CONFIRMED";
        this.createdAt = createdAt != null ? createdAt : LocalDate.now();
    }
}