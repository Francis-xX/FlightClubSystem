package com.frankxie.service.impl;

import com.frankxie.mapper.AdminMapper;
import com.frankxie.pojo.Admin;
import com.frankxie.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

/**
 * 管理员服务实现类
 * 实现管理员登录验证，通过数据库比对账号密码来确认身份
 */
@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private AdminMapper adminMapper;

    /**
     * Authenticates an admin by account and password.
     *
     * @param admin the Admin object containing account and password for authentication
     * @return the Admin entity if authentication is successful, null otherwise
     * @throws IllegalArgumentException if the input Admin object or its required fields are null
     */
    @Override
    public Admin adminLogin(Admin admin) {
        // Input validation
        Assert.notNull(admin, "Admin object cannot be null");
        Assert.notNull(admin.getAdminAccount(), "Admin account cannot be null");
        Assert.notNull(admin.getAdminPassword(), "Admin password cannot be null");

        logger.info("Attempting to authenticate admin with account: {}", admin.getAdminAccount());

        // Query admin by account and password
        Admin result = adminMapper.selectByAccountAndPassword(admin);

        if (result != null) {
            logger.info("Admin authentication successful for account: {}", admin.getAdminAccount());
        } else {
            logger.warn("Admin authentication failed for account: {}", admin.getAdminAccount());
        }

        return result;
    }
}
