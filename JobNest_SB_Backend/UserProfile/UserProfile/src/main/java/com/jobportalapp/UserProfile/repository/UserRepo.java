package com.jobportalapp.UserProfile.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<com.jobportalapp.UserProfile.model.User,Integer> {

    public Optional<com.jobportalapp.UserProfile.model.User> findByUnameAndEmail(String uname, String email);

    // Check if an email already exists
    boolean existsByEmail(String email);

    // Check if a username already exists
    boolean existsByUname(String uname);
    }


