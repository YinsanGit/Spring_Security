package com.example.jwt;

import com.example.Security.CustomUserDetail;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

import java.security.Key;

@Service

public interface jwtService {
    //example when user access toke then check
    // username name and password correct or not
    Claims extractClaims(String token);
    Key getKey();
    String generateToken(CustomUserDetail customUserDetail);
    String refreshToken(CustomUserDetail customUserDetail);

    boolean validateToken(String token);



}
