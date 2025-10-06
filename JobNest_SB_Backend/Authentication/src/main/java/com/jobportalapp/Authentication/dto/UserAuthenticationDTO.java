package com.jobportalapp.Authentication.dto;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Entity
@Table(name = "auth-users")
@AllArgsConstructor
@Getter
@Builder
public class UserAuthenticationDTO {
    public UserAuthenticationDTO() {
        super();
    }

    public UserAuthenticationDTO( String uname, String email, String password) {
        this.uname = uname;
        this.email = email;
        this.password = password;
    }

    @Id
    private Integer uid;



    private String uname;

    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @NotNull(message = "Password cannot be null")
    private String password;

    @Transient
    private String action;  // New field to indicate the CRUD action (CREATE, UPDATE, DELETE)

    // Getters and setters

    public Integer getUid() {
        return uid;
    }

    public void setUid(Integer uid) {
        this.uid = uid;
    }

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
