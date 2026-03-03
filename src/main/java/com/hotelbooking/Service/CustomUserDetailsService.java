package com.hotelbooking.Service;

import com.hotelbooking.entity.User;
import com.hotelbooking.repository.InMemoryRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    private final InMemoryRepository repository;
    
    public CustomUserDetailsService(InMemoryRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repository.findUserByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("L'utilisateur n'existe pas: " + username);
        }
        
        if (!user.isEnabled()) {
            throw new UsernameNotFoundException("L'utilisateur a été désactivé: " + username);
        }
        
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            user.isEnabled(),
            true, true, true, 
            Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))
        );
    }
}