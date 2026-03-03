package com.hotelbooking.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelAgencyPrice {
    private Long hotelId;
    private Long agencyId;
    private Double discountRate; 
    private Double specialPrice; 
    
    /* @Override
    public String toString() {
        return "HotelAgencyPrice{" +
                "hotelId=" + hotelId +
                ", agencyId=" + agencyId +
                ", discountRate=" + discountRate +
                ", specialPrice=" + specialPrice +
                '}';
    }
    */
}