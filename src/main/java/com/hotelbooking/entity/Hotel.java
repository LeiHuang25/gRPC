package com.hotelbooking.entity;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Hotel {
    private Long id;
    private String name;
    private int stars;
    private Address address;
    private String description;
    private List<Room> rooms;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Address {
        private String country;
        private String city;
        private String street;
        private String number;
        private String lieuDit;
        private String positionGps;
    }
}