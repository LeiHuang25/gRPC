package com.hotelbooking.Service;

import com.hotelbooking.entity.User;
import com.hotelbooking.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    private final InMemoryRepository repository;
    
    public AuthService(InMemoryRepository repository) {
        this.repository = repository;
    }
    
    public User authenticate(String username, String password) {
        User user = repository.findUserByUsername(username);
        
        if (user != null && repository.matchesPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }
    
    public User findUserByUsername(String username) {
        return repository.findUserByUsername(username);
    }
}