package com.project.userservice.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.project.userservice.dtos.SendEmailEventDto;
import com.project.userservice.models.Token;
import com.project.userservice.models.User;
import com.project.userservice.reposotories.TokenRepository;
import com.project.userservice.reposotories.UserRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;


@Service
public class UserService {
    private UserRepository userRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private TokenRepository tokenRepository;
    private KafkaTemplate<String,String> kafkaTemplate;
    private ObjectMapper objectMapper;

    @Autowired
    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder bCryptPasswordEncoder,
                       KafkaTemplate<String,String> kafkaTemplate,
                       ObjectMapper objectMapper,
                       TokenRepository tokenRepository)
    {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tokenRepository = tokenRepository;
        this.objectMapper=objectMapper;
        this.kafkaTemplate=kafkaTemplate;
    }

    public User signUp(String name, String email, String password) throws JsonProcessingException {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        User u= new User();
        u.setEmail(email);
        u.setName(name);
        u.setHashPassword(bCryptPasswordEncoder.encode(password));
        User user = userRepository.save(u);

        SendEmailEventDto sendEmailEventDto = new SendEmailEventDto();
        sendEmailEventDto.setTo(email);
        sendEmailEventDto.setFrom("infoprojectproduct@gmail.com");
        sendEmailEventDto.setSubject("Welcome to User Service");
        sendEmailEventDto.setBody("Hello " + name + ", welcome to our service!");

        kafkaTemplate.send("sendEmail", objectMapper.writeValueAsString(sendEmailEventDto));


        return user;


    }

    public Token login(String email, String password) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            // throw user not exists exception
            return null;
        }

        User user = userOptional.get();
        if (!bCryptPasswordEncoder.matches(password, user.getHashPassword())) {
            // throw password not matching exception
            return null;
        }
        Token token = getToken(user);

        Token savedToken = tokenRepository.save(token);
        return savedToken;



    }
//    private static Token getToken(User user) {
//        LocalDate today = LocalDate.now();
//        LocalDate thirtyDaysLater = today.plus(30, ChronoUnit.DAYS);
//
//        // Convert LocalDate to Date
//        Date expiryDate = Date.from(thirtyDaysLater.atStartOfDay(ZoneId.systemDefault()).toInstant());
//
//        Token token = new Token();
//        token.setUser(user);
//        token.setExpiringAt(expiryDate);
//        token.setValue(JWTUtil.generateToken(user.getId(), user.getEmail()));
//        return token;
//    }
private static Token getToken(User user) {
    LocalDate today = LocalDate.now();
    LocalDate thirtyDaysLater = today.plus(30, ChronoUnit.DAYS);

    // Convert LocalDate to Date
    Date expiryDate = Date.from(thirtyDaysLater.atStartOfDay(ZoneId.systemDefault()).toInstant());

    Token token = new Token();
    token.setUser(user);
    token.setExpiringAt(expiryDate);
    token.setValue(RandomStringUtils.randomAlphanumeric(128));
    return token;
}

    public void logout(String token) {
        Optional<Token> token1 = tokenRepository.findByValueAndDeletedEquals(token, false);

        if (token1.isEmpty()) {
            // throw TokenNotExistsOrAlreadyExpiredException();
            return;
        }

        Token tkn = token1.get();

        tkn.setDeleted(true);
        tokenRepository.save(tkn);
    }
    public User validateToken(String token) {
        Optional<Token> tkn = tokenRepository.
                findByValueAndDeletedEqualsAndExpiringAtGreaterThan(token, false, new Date());

        if (tkn.isEmpty()) {
            return null;
        }

        // TODO 2: Instead of validating via the DB, as the token is now a JWT
        // token, validate using JWT

        return tkn.get().getUser();
    }
//    public User validateToken(String token) {
////        Optional<Token> tkn = tokenRepository.
////                findByValueAndDeletedEqualsAndExpiringAtGreaterThan(token, false, new Date());
////
////        if (tkn.isEmpty()) {
////            return null;
////        }
////
////        // TODO 2: Instead of validating via the DB, as the token is now a JWT
////        // token, validate using JWT
////
////        return tkn.get().getUser();
//        Claims claims = JWTUtil.parseToken(token);
//
//        Long userId = claims.get("userId", Long.class);
//
//        return userRepository.findById(userId).orElse(null);
//    }




}
