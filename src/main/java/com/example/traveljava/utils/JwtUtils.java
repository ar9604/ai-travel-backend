package com.example.traveljava.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责 token 的签发和解析
 * token 里写着"这个 token 属于谁、什么时候过期"，并由密钥签名防伪造
 */
@Component
public class JwtUtils {

    // 签名密钥：从配置读取（配置里再从环境变量 JWT_SECRET 注入），HS256 要求至少 32 字符
    @Value("${jwt.secret}")
    private String secret;

    // token 有效期：24 小时
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发 token：把用户名写进载荷并设置过期时间
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username) // 这个 token 属于谁
                .issuedAt(new Date()) // 签发时间
                .expiration(new Date(System.currentTimeMillis() + EXPIRE_MS)) // 过期时间
                .signWith(getKey()) // 用密钥签名，防篡改
                .compact();
    }

    /**
     * 解析 token：合法则返回用户名；过期/被篡改/格式错误都会抛异常（由拦截器统一兜住返回 401）
     */
    public String parseUsername(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getKey()) // 用同一把密钥验签
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject(); // 取回当初写进去的用户名
    }
}
