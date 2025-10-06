package com.jobportalapp.UserProfile.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "users")
public class User {

    public User(){
        super();
    }

    public User(String uname, String email, String password, String action) {
        this.uname = uname;
        this.email = email;
        this.password = password;
        this.action = action;
    }

    @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int uid;
    @NotBlank(message = "Username cannot be blank")
    @NotNull(message = "Username cannot be null")
    private String uname;

    @Email(message = "Email should be valid")
    private String email;
    @NotBlank(message = "Password cannot be blank")
    @NotNull(message = "Password cannot be null")
    private String password;

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
    }



    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    @Transient
    private String action;  // New field to indicate the CRUD action (CREATE, UPDATE, DELETE)



    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }





}
