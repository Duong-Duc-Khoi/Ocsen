package com.example.SouvenirAPI.Utils.Jwts;

import com.example.SouvenirAPI.Config.JwtProperties;
import com.example.SouvenirAPI.DTO.Auth.CustomUserDetails;
import com.example.SouvenirAPI.DTO.Auth.JwtResponse;
import com.example.SouvenirAPI.DTO.Auth.RefreshTokenRequest;
import com.example.SouvenirAPI.DTO.UserDTO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtService {
    private final JwtProperties jwtProperties;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Không có người dùng nào đang đăng nhập");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getId();
        }

        throw new RuntimeException("Không thể lấy thông tin người dùng");
    }

    public String generateAccessToken(UserDTO dto) {
        Date now = new Date();
        Date expDate = new Date(now.getTime() + jwtProperties.getAccessExpirationMs());
        return Jwts.builder()
                .setSubject(dto.getUsername())
                .claim("userID", dto.getId())
                .claim("roles", dto.getRole())
                .setIssuedAt(now)
                .setExpiration(expDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(UserDTO dto) {
        Date now = new Date();
        Date expDate = new Date(now.getTime() + jwtProperties.getRefreshExpirationMs());
        return Jwts.builder()
                .setSubject(dto.getUsername())
                .claim("UserID", dto.getId())
                .claim("role", dto.getRole())
                .setIssuedAt(now)
                .setExpiration(expDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims getClaimsFromToken(String token) {
        return
                Jwts.parserBuilder()
                        .setSigningKey(getSigningKey())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
    }

    public JwtResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(refreshToken)
                    .getBody();

            String username = claims.getSubject();

            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtProperties.getAccessExpirationMs());

            String newAccessToken = Jwts.builder()
                    .setSubject(username)
                    .claim("userID", claims.get("userID"))
                    .claim("roles", claims.get("roles"))
                    .setIssuedAt(now)
                    .setExpiration(expiryDate)
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();

            return new JwtResponse(refreshToken);

        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Refresh token expired");
        } catch (JwtException e) {
            throw new RuntimeException("Invalid refresh token");
        }
    }

}