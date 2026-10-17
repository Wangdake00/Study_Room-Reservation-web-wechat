package org.example.springboot.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT工具类 - 负责Token的生成、解析和验证
 * JWT（JSON Web Token）是一种无状态的身份认证机制
 * 特点：服务端无需存储会话，Token包含用户信息，支持跨域
 */
@Component
public class JwtUtil {

    /**
     * Token过期时间（毫秒），从配置文件读取
     * 默认值：86400000毫秒 = 24小时
     */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 签名密钥，使用HS512算法自动生成安全密钥
     * HS512：HMAC-SHA-512 加密算法，安全性高
     */
    private SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    /**
     * 生成JWT Token
     * @param username 用户名，作为Token的主题（Subject）
     * @return 生成的JWT字符串
     */
    public String generateToken(String username) {
        Date now = new Date();  // 当前时间
        Date expiryDate = new Date(now.getTime() + expiration);  // 过期时间

        // JWT由三部分组成：Header.Payload.Signature
        return Jwts.builder()
                .setSubject(username)        // Payload：存储用户名
                .setIssuedAt(now)            // Payload：签发时间
                .setExpiration(expiryDate)   // Payload：过期时间
                .signWith(secretKey)         // Signature：使用密钥签名
                .compact();                  // 压缩成字符串
    }

    /**
     * 解析JWT Token，获取载荷（Claims）
     * @param token JWT字符串
     * @return 包含用户信息的Claims对象
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)    // 设置签名密钥用于验证
                .build()
                .parseClaimsJws(token)       // 解析Token并验证签名
                .getBody();                  // 获取载荷部分
    }

    /**
     * 从Token中提取用户名
     * @param token JWT字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();  // Subject字段存储的是用户名
    }

    /**
     * 验证Token是否有效
     * 检查：签名是否正确、Token是否过期
     * @param token JWT字符串
     * @return true=有效，false=无效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            // 异常情况：签名错误、Token过期、格式错误等
            return false;
        }
    }
}
