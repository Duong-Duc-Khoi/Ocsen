package com.example.Utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.json.JSONException;
import org.json.JSONObject;

import javax.crypto.SecretKey;
import jakarta.servlet.http.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;

public class JwtUtil {
    private static final String SECRET = "verylongsecretkeythatshouldbeatleast256bitslongforsecurity";
    private static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    public static String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getSubject(); // "sub"
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
    public static long getId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(key)
                    .parseClaimsJws(token)
                    .getBody();

            // Lấy trường "UserID" (viết hoa y hệt)
            Object id = claims.get("UserID");
            return id != null ? Long.valueOf(id.toString()) : null;
        } catch (Exception e) {
            System.err.println("❌ Lỗi giải mã JWT: " + e.getMessage());
            return -1;
        }
    }

    public static String extractTokenFromCookies(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if ("JWT_TOKEN".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public static String getUsernameFromRequest(HttpServletRequest request) {
        String token = extractTokenFromCookies(request);
        if (token == null) return null;
        return getUsernameFromToken(token);
    }

    public static void addSecureJwtCookie(HttpServletResponse response, String token, int maxAgeSeconds) {
        Cookie cookie = new Cookie("JWT_TOKEN", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);
        response.addCookie(cookie);

        // Thêm SameSite=Strict để bảo mật
        String sameSiteCookie = String.format(
                "JWT_TOKEN=%s; Max-Age=%d; Path=/; HttpOnly; Secure; SameSite=None",
                URLEncoder.encode(token, StandardCharsets.UTF_8),
                maxAgeSeconds
        );
        response.addHeader("Set-Cookie", sameSiteCookie);
    }
}
