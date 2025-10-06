package com.jobportalapp.Authentication.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportalapp.Authentication.dto.UserAuthenticationDTO;
import com.jobportalapp.Authentication.model.User;
import com.jobportalapp.Authentication.repository.UserAuthenticationRepo;

import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
public class UserAuthenticationKafkaConsumer{

    @Autowired
    private UserAuthenticationRepo userAuthenticationRepo;



    private final ObjectMapper mapper = new ObjectMapper();

    @KafkaListener(topics = "user-topic", groupId = "job-auth-group")
    public void consumeMessage(String message) throws JsonProcessingException {
        UserAuthenticationDTO employee = mapper.readValue(message, UserAuthenticationDTO.class);

        String action = employee.getAction();
        if (action == null) {
            action = "CREATE"; // Default to CREATE if no action specified
        }

        switch (action.toUpperCase()) {
            case "CREATE":
                System.out.println("saving user");
                System.out.println(employee.getUid());
                System.out.println(employee.getEmail());
                System.out.println(employee.getPassword());
                System.out.println(employee.getAction());
                System.out.println(employee.getUname());
                userAuthenticationRepo.save(employee);
                break;

            case "UPDATE":
                Optional<UserAuthenticationDTO> existingEmployee = userAuthenticationRepo.findById(employee.getUid());
                if (existingEmployee.isPresent()) {
                    UserAuthenticationDTO e = existingEmployee.get();

                    if (employee.getEmail() != null) e.setEmail(employee.getEmail());
                    if (employee.getPassword() != null) e.setPassword(employee.getPassword());
                    userAuthenticationRepo.save(e);
                }
                break;

            case "DELETE":
                userAuthenticationRepo.deleteById(employee.getUid());
                break;

            default:
                // You can log unknown action here
                break;
        }
    }

    public Map<String,String> loginUser(User u) {

        Optional<UserAuthenticationDTO> optU= Optional.ofNullable(userAuthenticationRepo.findByEmail(u.getEmail()));
        if(optU.isEmpty()) {
            return null;
        }
        UserAuthenticationDTO user = optU.get();
        System.out.println("THIS IS USERID" + user.getUid());
        if(user.getPassword().equals(u.getPassword())) {
            String token = generateToken(user.getUid(),user.getUname());
            return Map.of("token", token);

        }
        return null;

    }

    public String generateToken(Integer uid,String uname) {
        String token = Jwts.builder()
                .setSubject(uname)
                .claim("uid", uid)
                .setIssuedAt(new Date())
                .setExpiration(Date.from(LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()))
                .signWith(SignatureAlgorithm.HS256, "secretkey".getBytes(StandardCharsets.UTF_8))
                .compact();

        return token;

    }
}
