package com.example.jwt;

import com.example.Security.CustomUserDetail;
import com.example.Security.CustomUserDetailService;
import com.example.exception.CustomMessageExeception;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class jwtServiceImpl extends jtwConfig implements jwtService{

    private final CustomUserDetailService customUserDetailService;

    @Override
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getKey())        // use verifyWith instead of deprecated setSigningKey()
                .build()
                .parseSignedClaims(token)    // use parseSignedClaims for signed JWTs
                .getPayload();
    }

    @Override
    public Key getKey() {

        byte[] keys = Decoders.BASE64.decode(getSecret());

        return Keys.hmacShaKeyFor(keys);
    }

    @Override
    public String generateToken(CustomUserDetail customUserDetail) {
        List<String> roles = new ArrayList<>();
        customUserDetail.getAuthorities().forEach(role ->
                roles.add(role.getAuthority()));
        Instant currentDateTime = Instant.now();

        return Jwts.builder().subject(customUserDetail.getUsername())
                .claim("authorization", customUserDetail.getAuthorities()
                        .stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())

                )
                .claim("roles", roles)
                .claim("isEnable", customUserDetail.isEnabled())
                .issuedAt(Date.from(currentDateTime))
                .expiration(Date.from(currentDateTime.plusSeconds(getExpiration())))
                .signWith(getKey())
                .compact()
        ;
    }

    @Override
    public String refreshToken(CustomUserDetail customUserDetail) {
        // TODO implement refresh token
        Instant currentDateTime = Instant.now();
        return Jwts.builder().subject(customUserDetail.getUsername())
                .claim("authorization", customUserDetail.getAuthorities()
                        .stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())

                )
                .claim("isEnable", customUserDetail.isEnabled())
                .issuedAt(Date.from(currentDateTime))
                .expiration(Date.from(currentDateTime.plusSeconds(getExpiration())))
                .signWith(getKey())
                .compact()
                ;
    }

    @Override
    public boolean validateToken(String token) {
        final String username = extractUsernameByToken(token);
        UserDetails userDetails = customUserDetailService.loadUserByUsername(username);
        return userDetails != null;
    }

    private String extractUsernameByToken(String token) {
        return extractClaimsFunction(token, Claims::getSubject);
    }

    private <T> T extractClaimsFunction(String token, Function<Claims, T> claimsTFunction) {
        final Claims claims = (Claims) extractClaimsByToken(token);
        return claimsTFunction.apply(claims);

    }

    private CustomMessageExeception extractClaimsByToken(String token) {
        var unauthorized = String.valueOf(HttpStatus.UNAUTHORIZED.value());
        try{
            Jwts.parser()
                    .verifyWith((SecretKey) getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (UnsupportedJwtException ex){
            log.error("Unsupported JWT Token {}", ex.getLocalizedMessage());
            throw new CustomMessageExeception("Token not supported", unauthorized);
        } catch (SignatureException | MalformedJwtException ex){
            log.error("JSON is invalid format {}", ex.getLocalizedMessage());
            throw new CustomMessageExeception("Json is invalid format", unauthorized);
        } catch (ExpiredJwtException ex){
            log.error("Token is expired {}", ex.getLocalizedMessage());
            throw new CustomMessageExeception("Token is expired", unauthorized);
        } catch (Exception ex){
            log.error("{}", ex.getLocalizedMessage());
            throw new CustomMessageExeception("Unknown error", unauthorized);
        }

        return null;
    }
}
