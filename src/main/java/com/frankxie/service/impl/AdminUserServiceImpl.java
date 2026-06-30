package com.frankxie.service.impl;

import com.frankxie.mapper.AdminMapper;
import com.frankxie.mapper.AdminUserMapper;
import com.frankxie.pojo.Admin;
import com.frankxie.pojo.AdminUser;
import com.frankxie.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 管理员用户服务实现类
 * 处理管理员信息查询、更新和密码修改等业务逻辑
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Override
    public AdminUser getAdminUserById(Integer id) {
        return adminUserMapper.selectById(id);
    }

    @Override
    public AdminUser getAdminUserByUsername(String username) {
        return adminUserMapper.selectByUsername(username);
    }

    @Override
    public void updateAdminUser(AdminUser adminUser) {
        adminUserMapper.updateById(adminUser);
    }

    @Override
    public boolean changePassword(String username, String currentPassword, String newPassword) {
        // 通过 admin 表校验当前密码
        Admin admin = new Admin();
        admin.setAdminAccount(username);
        admin.setAdminPassword(currentPassword);
        Admin verified = adminMapper.selectByAccountAndPassword(admin);
        if (verified == null) {
            return false;
        }
        // 更新 admin 表密码
        Admin updateAdmin = new Admin();
        updateAdmin.setAdminAccount(username);
        updateAdmin.setAdminPassword(newPassword);
        adminMapper.updateAdmin(updateAdmin);
        // 同步更新 admin_user 表密码
        adminUserMapper.updatePasswordByUsername(username, newPassword);
        return true;
    }
}
