package com.jobportalapp.Authentication.controller;

import com.jobportalapp.Authentication.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import com.jobportalapp.Authentication.dto.UserAuthenticationDTO;
import com.jobportalapp.Authentication.repository.UserAuthenticationRepo;
import com.jobportalapp.Authentication.service.UserAuthenticationKafkaConsumer;

import jakarta.validation.Valid;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class UserAuthenticationController {

    @Autowired
    private UserAuthenticationRepo userAuthenticationRepo;



    @Autowired
    private UserAuthenticationKafkaConsumer userAuthenticationKafkaConsumer;


    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User u, HttpServletResponse response) {
        Map<String, String> result = userAuthenticationKafkaConsumer.loginUser(u);

        if (result == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        }

        String token = result.get("token");

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", "Login successful");
        responseBody.put("token", token);
        return ResponseEntity.ok(responseBody);

    }

    @GetMapping("/status")
    public ResponseEntity<?> checkAuthStatus(@RequestHeader(name = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("loggedIn", false));
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix

        try {
            Claims claims = Jwts.parser()
                    .setSigningKey("secretkey".getBytes(StandardCharsets.UTF_8))
                    .parseClaimsJws(token)
                    .getBody();

            String uname = claims.getSubject();
            Integer uid = (Integer) claims.get("uid");

            return ResponseEntity.ok(Map.of(
                    "loggedIn", true,
                    "username", uname,
                    "uid", uid
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("loggedIn", false));
        }
    }
}
