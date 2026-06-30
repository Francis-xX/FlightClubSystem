package com.frankxie.service;

import com.frankxie.pojo.AdminUser;

/**
 * 管理员用户服务接口
 * 提供管理员信息查询、更新和密码修改功能
 */
public interface AdminUserService {
    /** 根据ID获取管理员信息 */
    AdminUser getAdminUserById(Integer id);
    
    /** 根据用户名获取管理员信息（登录验证用） */
    AdminUser getAdminUserByUsername(String username);
    
    /** 更新管理员信息 */
    void updateAdminUser(AdminUser adminUser);
    
    /** 修改密码，需验证原密码 */
    boolean changePassword(String username, String currentPassword, String newPassword);
}
