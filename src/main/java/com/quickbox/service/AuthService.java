package com.quickbox.service;

import com.quickbox.dto.LoginRequest;
import com.quickbox.dto.LoginResponse;
import com.quickbox.model.User;
import com.quickbox.repository.UserRepository;
import com.quickbox.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailOrPhone(
            request.getEmailOrPhone(), 
            request.getEmailOrPhone()
        );
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid credentials");
        }
        
        User user = userOpt.get();
        
        if (!user.getActive()) {
            throw new RuntimeException("User account is disabled");
        }
        
        // For demo purposes, we'll use plain text comparison
        // In production, use passwordEncoder.matches(request.getPassword(), user.getPassword())
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // Fallback for demo: if password is not encoded, check plain text
            if (!request.getPassword().equals(user.getPassword())) {
                throw new RuntimeException("Invalid credentials");
            }
        }
        
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        
        return new LoginResponse(
            token,
            user.getRole(),
            user.getEmail(),
            user.getFullName(),
            user.getId()
        );
    }
}


