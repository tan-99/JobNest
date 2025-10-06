package com.jobportalapp.UserProfile.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.jobportalapp.UserProfile.model.User;

import com.jobportalapp.UserProfile.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v")
public class UserController {

    @Autowired
    private UserService userService;

    // Register
    @PostMapping("/user")
    public ResponseEntity<User> adduser(@Valid @RequestBody User u) throws JsonProcessingException {
        User uu = userService.addUser(u);
        return new ResponseEntity<>(uu, HttpStatus.CREATED);
    }

    // Get all users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // Delete user by ID
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("User deleted with ID: " + id);
    }

    // Update user (name or email)
    @PutMapping("/user/{id}")
    public ResponseEntity<User> updateUser(@PathVariable int id, @RequestBody User updatedUser) {
        User updated = userService.updateUser(id, updatedUser);
        return ResponseEntity.ok(updated);
    }



    @GetMapping("/user")
    public String getUser() {
        return "Hello Everyone I am token protected";
    }


}
