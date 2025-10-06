package com.jobportalapp.UserProfile.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.jobportalapp.UserProfile.model.User;

import java.util.List;

public interface UserServiceInterface {


    User addUser(User u) throws JsonProcessingException;

    List<User> getAllUsers();

    void deleteUserById(int id);

    User updateUser(int id, User updatedUser);

//        Map<String, String> loginUser(String uname, String email);
}


