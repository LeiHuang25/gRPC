package com.hotelbooking.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    
    private String username;
    
    private String password;
    
    private String displayName;
    private String role; // ROLE_CLIENT, ROLE_AGENCY, ROLE_ADMIN
    private boolean enabled = true;
    

    
    /* @Override
    public boolean equals(Object o) { ... }
    
    @Override
    public int hashCode() { ... }
    
    @Override
    public String toString() { ... }
    */
}