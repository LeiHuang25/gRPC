package com.hotelbooking.entity;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Room {
    private Long Id; 
    private Long hotelId; 
    private int numberOfBeds;
    private double basePrice;
    
    private String type;      
    private boolean available; 
    private byte[] image;
    public byte[] getImageData() {
        return this.image;
    }
}