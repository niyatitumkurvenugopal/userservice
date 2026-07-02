//package com.project.userservice.utilities;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//
//import javax.crypto.SecretKey;
//import java.util.Date;
//
//public class JWTUtil {
//
//    private static final String SECRET = "mySuperSecretKeyForJwtGeneration12345678901234567890";
//
//    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());
//
//    public static String generateToken(Long userId, String email) {
//
//        return Jwts.builder()
//                .subject(email)
//                .claim("userId", userId)
//                .issuedAt(new Date())
//                .expiration(
//                        new Date(System.currentTimeMillis()
//                                + 30L * 24 * 60 * 60 * 1000)
//                )
//                .signWith(KEY)
//                .compact();
//    }
//    public static Claims parseToken(String jwt) {
//        return Jwts.parser()
//                .verifyWith(KEY)
//                .build()
//                .parseSignedClaims(jwt)
//                .getPayload();
//    }
//}