package com.quickbox.config;

import com.quickbox.model.*;
import com.quickbox.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (userRepository.findByEmail("admin@quickbox.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@quickbox.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setFullName("Admin User");
            admin.setActive(true);
            userRepository.save(admin);
            System.out.println("Created default admin: admin@quickbox.com / admin123");
        }
        
        // Create default dispatcher
        if (userRepository.findByEmail("dispatcher@quickbox.com").isEmpty()) {
            User dispatcher = new User();
            dispatcher.setEmail("dispatcher@quickbox.com");
            dispatcher.setPassword(passwordEncoder.encode("dispatcher123"));
            dispatcher.setRole(Role.DISPATCHER);
            dispatcher.setFullName("Dispatcher User");
            dispatcher.setActive(true);
            userRepository.save(dispatcher);
            System.out.println("Created default dispatcher: dispatcher@quickbox.com / dispatcher123");
        }
        
        // Create default rider
        if (userRepository.findByEmail("rider@quickbox.com").isEmpty()) {
            User rider = new User();
            rider.setEmail("rider@quickbox.com");
            rider.setPassword(passwordEncoder.encode("rider123"));
            rider.setRole(Role.RIDER);
            rider.setFullName("Rider User");
            rider.setZone("Zone A");
            rider.setVehicle("Motorcycle");
            rider.setActive(true);
            rider.setOnline(true);
            userRepository.save(rider);
            System.out.println("Created default rider: rider@quickbox.com / rider123");
        }
        
        // Create default client
        if (userRepository.findByEmail("client@quickbox.com").isEmpty()) {
            User client = new User();
            client.setEmail("client@quickbox.com");
            client.setPassword(passwordEncoder.encode("client123"));
            client.setRole(Role.CLIENT);
            client.setFullName("Client User");
            client.setActive(true);
            userRepository.save(client);
            System.out.println("Created default client: client@quickbox.com / client123");
        }
    }
}


