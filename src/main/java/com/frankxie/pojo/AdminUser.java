package com.frankxie.pojo;

import java.time.LocalDateTime;

/**
 * 管理员用户实体类
 *
 * 这个类和 Admin 类的区别在于：Admin 是早期设计的管理员模型，比较简单；
 * 而 AdminUser 是后来为了支持前后端分离重新设计的管理员模型，字段更丰富。
 *
 * AdminUser 作为新版管理后台的用户信息载体，额外支持了：
 * - 头像上传功能（avatarPath 字段存储头像文件路径）
 * - 最后登录时间记录
 * - 账号创建时间
 *
 * 在登录认证流程中，系统会优先查找 AdminUser 表来验证管理员身份，
 * 验证通过后生成 JWT Token 给前端使用。
 */
public class AdminUser {

    // 主键 ID，自增
    private Integer id;
    // 登录用户名，唯一标识
    private String username;
    // 密码（加密存储）
    private String password;
    // 管理员真实姓名，用于前端展示
    private String name;
    // 邮箱地址
    private String email;
    // 手机号
    private String phone;
    // 头像文件的存储路径，相对于 uploads 目录。前端通过拼接后端地址来显示头像
    private String avatarPath;
    // 最后一次登录的时间，每次登录成功时更新
    private LocalDateTime lastLogin;
    // 账号创建时间
    private LocalDateTime createdAt;

    // ==================== Getter / Setter ====================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
