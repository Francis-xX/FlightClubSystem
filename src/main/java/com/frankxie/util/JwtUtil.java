package com.frankxie.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT (JSON Web Token) 工具类
 *
 * 在前后端分离架构中，我不能再依赖传统的 Session 来维持登录状态了，
 * 因为前后端可能运行在不同的域上，Session 依赖 Cookie，跨域时会出各种问题。
 *
 * 所以我选择了 JWT 方案：用户登录成功后，服务端生成一个签名过的 Token 返回给前端，
 * 前端在之后的每次请求中都在 Authorization 请求头里带上这个 Token，
 * 服务端通过验证 Token 的签名和有效期来确认用户身份。
 *
 * 这样做的好处是：
 * - 无状态：服务端不需要存储会话信息，天然适合分布式部署
 * - 前端完全掌控 Token 的存储方式（我选择存在 localStorage）
 * - 跨域友好：Token 通过请求头传递，不受 Cookie 的同源策略限制
 *
 * 安全方面的考虑：
 * - 使用 HMAC-SHA256 签名算法，保证 Token 不会被篡改
 * - Token 设置了 7 天有效期，过期后用户需要重新登录
 * - 密钥长度足够（超过256位），防止暴力破解
 */
@Component
public class JwtUtil {

    // JWT 签名密钥。这个密钥必须足够长（至少256位），否则 HMAC-SHA256 会报错。
    // 在实际生产环境中，这个值应该从配置文件或环境变量中读取，不应该硬编码在代码里。
    // 但这是一个课程项目，为了简化就先这样处理了。
    private static final String SECRET_KEY = "boxing-club-management-system-secret-key-for-jwt-token-generation-2024";
    private static final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // Token 有效期设为 7 天。考虑到这是健身房管理系统，用户不会频繁登录，
    // 7 天的有效期在便利性和安全性之间取了一个平衡。
    private static final long EXPIRATION_TIME = 7 * 24 * 60 * 60 * 1000;

    /**
     * 生成 JWT Token
     *
     * 当用户登录成功后，我调用这个方法生成一个 Token 返回给前端。
     * Token 里包含了用户账号和用户类型（admin 或 user），这样后续验证时就能知道是谁在操作，
     * 以及他有什么权限。
     *
     * @param account  用户账号，作为 Token 的 subject
     * @param userType 用户类型，"admin" 表示管理员，"user" 表示普通会员
     * @return 签名后的 JWT Token 字符串
     */
    public String generateToken(String account, String userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("account", account);
        claims.put("userType", userType);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(account)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 从 Token 中提取用户账号
     *
     * 前端请求到达后端时，我需要知道是哪个用户在操作。
     * 通过解析 Token 的 subject 字段就能拿到用户账号。
     *
     * @param token 前端传来的 JWT Token
     * @return 用户账号
     */
    public String getAccountFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 从 Token 中提取用户类型
     *
     * 有些接口只有管理员才能访问，有些只有会员才能访问。
     * 通过这个方法我可以判断当前请求者的角色，从而做权限控制。
     *
     * @param token 前端传来的 JWT Token
     * @return "admin" 或 "user"
     */
    public String getUserTypeFromToken(String token) {
        return (String) getClaimsFromToken(token).get("userType");
    }

    /**
     * 验证 Token 是否有效
     *
     * 有效的条件是：能够正确解析（签名没被篡改）且没有过期。
     * 如果 Token 被人修改过，解析时签名验证会失败，直接抛异常；
     * 如果 Token 已经过期了，expiration 会在当前时间之前。
     * 两种情况我都返回 false，让调用方去处理（通常是返回 401 状态码让用户重新登录）。
     *
     * @param token 待验证的 JWT Token
     * @return true 表示有效，false 表示无效或已过期
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从 Token 中解析出 Claims（载荷信息）
     *
     * 这是一个内部方法，所有从 Token 中提取信息的操作都最终调用它。
     * 解析过程中 JJWT 库会自动验证签名，如果 Token 被篡改过会直接抛出异常。
     *
     * @param token JWT Token 字符串
     * @return 解析出的 Claims 对象，包含我在生成时放入的所有信息
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
