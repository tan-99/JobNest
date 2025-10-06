package com.jobportalapp.UserProfile.service;

import com.jobportalapp.UserProfile.exception.DuplicateEmailException;
import com.jobportalapp.UserProfile.exception.DuplicateUsernameException;
import com.jobportalapp.UserProfile.model.User;
import com.jobportalapp.UserProfile.repository.UserRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportalapp.UserProfile.service.UserServiceInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserServiceInterface {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public User addUser(User e) throws JsonProcessingException {
        // Check for duplicate email
        System.out.println(e.getUname() + " new user");
        if (userRepo.existsByEmail(e.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + e.getEmail());
        }

        // Check for duplicate username
        if (userRepo.existsByUname(e.getUname())) {
            throw new DuplicateUsernameException("Username already exists: " + e.getUname());
        }

        // Build user object (ID will be auto-generated)
        User newUser = new User();
        newUser.setUname(e.getUname());
        newUser.setEmail(e.getEmail());
        newUser.setPassword(e.getPassword());
        newUser.setAction("CREATE");

// Save to DB — now uid is populated
        User savedUser = userRepo.save(newUser);

        // Send user data to Kafka
        String userString = new ObjectMapper().writeValueAsString(savedUser);
        System.out.println("This is the user string " +userString);
        kafkaTemplate.send("user-topic", userString);

        // Save and return the user
        return savedUser;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Override
    public void deleteUserById(int id) {
        Optional<User> userOpt = userRepo.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setAction("DELETE");

            try {
                String json = new ObjectMapper().writeValueAsString(user);
                kafkaTemplate.send("user-topic", json);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }

            userRepo.deleteById(id);
        } else {
            throw new RuntimeException("User not found with ID: " + id);
        }
    }

    @Override
    public User updateUser(int id, User updatedUser) {
        User existingUser = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

        if (updatedUser.getEmail() != null) {
            existingUser.setEmail(updatedUser.getEmail());
        }

        return userRepo.save(existingUser);
    }
}
