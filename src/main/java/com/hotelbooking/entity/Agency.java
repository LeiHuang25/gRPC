package com.hotelbooking.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.ArrayList;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Agency {
    private Long id;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private Double commissionRate; 
    private List<Long> hotelIds; 
    
    public void addHotelId(Long hotelId) {
        if (this.hotelIds == null) {
            this.hotelIds = new ArrayList<>();
        }
        this.hotelIds.add(hotelId);
    }
    
    /* @Override
    public String toString() {
        return "Agency{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", commissionRate=" + commissionRate +
                ", hotels=" + (hotelIds != null ? hotelIds.size() : 0) +
                '}';
    }
    */
}