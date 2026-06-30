package com.frankxie.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 操作人信息提取工具类
 *
 * 在做操作日志记录的时候，我需要知道"是谁干的"和"从哪里干的"。
 * 这个工具类就是专门负责从 HTTP 请求中提取这两个信息：操作人账号和客户端 IP。
 *
 * 操作人账号从 JWT Token 中解析得到——前端每次请求都会在 Authorization 头里带上 Token，
 * 我从里面把账号掏出来就行。如果 Token 不存在或者解析失败（比如过期了），
 * 就返回 "unknown"，毕竟日志还是要记的，只是不知道是谁操作而已。
 *
 * 客户端 IP 的获取要考虑反向代理的情况。如果系统部署在 Nginx 后面，
 * 那么 request.getRemoteAddr() 拿到的其实是 Nginx 的地址而不是用户的真实 IP。
 * 所以我优先从 X-Forwarded-For 和 X-Real-IP 这两个代理头里取。
 */
@Component
public class OperatorUtil {

    // 注入 JwtUtil 来做 Token 解析。这里用构造器注入而不是 @Autowired 字段注入，
    // 是因为构造器注入更有利于单元测试，也能让依赖关系更明确
    private final JwtUtil jwtUtil;

    public OperatorUtil(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 从 HTTP 请求中获取当前操作人的账号。
     *
     * 我的思路是：
     * 1. 先看请求头里有没有 Authorization 字段
     * 2. 有的话，检查是不是 "Bearer xxx" 格式（这是 JWT 的标准传递方式）
     * 3. 提取出 Token 部分，验证有效性后解析出账号
     * 4. 任何一步出问题就返回 "unknown"——不能因为解析失败就把整个请求搞崩
     *
     * @param request HTTP 请求对象
     * @return 操作人账号，解析失败时返回 "unknown"
     */
    public String getOperator(HttpServletRequest request) {
        try {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                if (jwtUtil.validateToken(token)) {
                    return jwtUtil.getAccountFromToken(token);
                }
            }
        } catch (Exception ignored) {
            // 这里故意吞掉异常。Token 解析失败不应该影响正常业务流程，
            // 顶多就是日志里记录的操作人是 "unknown" 而已
        }
        return "unknown";
    }

    /**
     * 获取客户端的真实 IP 地址。
     *
     * 为什么要设计成 static？因为获取 IP 不依赖任何实例状态，
     * 而且有些地方可能在没有 Spring 容器的上下文中也需要用到这个功能。
     *
     * IP 获取的优先级：
     * 1. X-Forwarded-For 头（最常见的代理转发头，Nginx、CDN 都用这个）
     * 2. X-Real-IP 头（Nginx 的另一种配置方式）
     * 3. request.getRemoteAddr()（直连时的兜底方案）
     *
     * 特别注意：X-Forwarded-For 可能包含多个 IP（经过多层代理），格式是 "客户端IP, 代理1IP, 代理2IP"，
     * 所以我只取逗号前面的第一个，那才是真正的客户端 IP。
     *
     * @param request HTTP 请求对象
     * @return 客户端 IP 地址字符串
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多层代理的情况下，X-Forwarded-For 会是逗号分隔的多个 IP，取第一个就是客户端真实 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
