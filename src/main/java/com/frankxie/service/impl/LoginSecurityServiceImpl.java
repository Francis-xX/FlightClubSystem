package com.frankxie.service.impl;

import com.frankxie.mapper.AdminMapper;
import com.frankxie.mapper.MemberMapper;
import com.frankxie.pojo.Admin;
import com.frankxie.pojo.Member;
import com.frankxie.service.LoginSecurityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Implementation of LoginSecurityService.
 * Note: Member login security features are disabled as the database schema
 * doesn't support login_fails, is_locked, and lock_time columns for members.
 */
@Service
public class LoginSecurityServiceImpl implements LoginSecurityService {

    private static final Logger logger = LoggerFactory.getLogger(LoginSecurityServiceImpl.class);

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Override
    public boolean handleAdminLoginFailure(String adminAccount) {
        if (adminAccount == null) {
            return false;
        }

        Admin admin = adminMapper.selectByAccount(adminAccount);
        if (admin == null) {
            return false;
        }

        // 增加登录失败次数
        adminMapper.incrementLoginFails(adminAccount);

        // 重新获取更新后的数据
        admin = adminMapper.selectByAccount(adminAccount);

        // 检查是否达到最大失败次数
        if (admin.getLoginFails() >= MAX_LOGIN_FAILURES) {
            adminMapper.lockAccount(adminAccount);
            logger.warn("Admin account {} has been locked due to {} failed login attempts", adminAccount,
                    admin.getLoginFails());
            return true;
        }

        logger.info("Admin account {} failed login attempt {}/{}", adminAccount, admin.getLoginFails(),
                MAX_LOGIN_FAILURES);
        return false;
    }

    @Override
    public boolean handleMemberLoginFailure(String memberAccount) {
        if (memberAccount == null) {
            return false;
        }

        // Member login security is disabled - no lock mechanism
        logger.info("Member account {} failed login attempt (security features disabled)", memberAccount);
        return false;
    }

    @Override
    public void resetAdminLoginFailures(String adminAccount) {
        if (adminAccount == null) {
            return;
        }

        adminMapper.resetLoginFails(adminAccount);
        logger.info("Reset login failures for admin account {}", adminAccount);
    }

    @Override
    public void resetMemberLoginFailures(String memberAccount) {
        if (memberAccount == null) {
            return;
        }

        // Member login security is disabled - nothing to reset
        logger.info("Reset login failures for member account {} (no-op, security features disabled)", memberAccount);
    }

    @Override
    public boolean isAdminAccountLocked(String adminAccount) {
        if (adminAccount == null) {
            return false;
        }

        Admin admin = adminMapper.selectByAccount(adminAccount);
        if (admin == null) {
            return false;
        }

        return Boolean.TRUE.equals(admin.getIsLocked());
    }

    @Override
    public boolean isMemberAccountLocked(String memberAccount) {
        // Member accounts cannot be locked (feature disabled)
        return false;
    }

    @Override
    public boolean checkAndUnlockAdminAccount(String adminAccount) {
        if (adminAccount == null) {
            return false;
        }

        Admin admin = adminMapper.selectByAccount(adminAccount);
        if (admin == null || !Boolean.TRUE.equals(admin.getIsLocked()) || admin.getLockTime() == null) {
            return false;
        }

        // 检查锁定时间是否已过期
        LocalDateTime lockTime = admin.getLockTime().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();

        long minutesPassed = Duration.between(lockTime, now).toMinutes();

        if (minutesPassed >= LOCKOUT_DURATION_MINUTES) {
            adminMapper.unlockAccount(adminAccount);
            logger.info("Admin account {} has been automatically unlocked after {} minutes", adminAccount,
                    minutesPassed);
            return true;
        }

        logger.info("Admin account {} remains locked. Unlock in {} minutes", adminAccount,
                LOCKOUT_DURATION_MINUTES - minutesPassed);
        return false;
    }

    @Override
    public boolean checkAndUnlockMemberAccount(String memberAccount) {
        // Member accounts cannot be locked (feature disabled)
        return false;
    }
}