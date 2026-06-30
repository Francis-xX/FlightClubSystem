package com.frankxie.service;

/**
 * 登录安全服务接口
 * 提供账号锁定、失败次数统计、自动解锁等安全防护功能，防止暴力破解密码
 */
public interface LoginSecurityService {

    /** 最大允许登录失败次数，超过后锁定账号 */
    int MAX_LOGIN_FAILURES = 5;

    /** 账号锁定时长（分钟），超过后自动解锁 */
    int LOCKOUT_DURATION_MINUTES = 30;

    /** 处理管理员登录失败，返回 true 表示账号已被锁定 */
    boolean handleAdminLoginFailure(String adminAccount);

    /** 处理会员登录失败，返回 true 表示账号已被锁定 */
    boolean handleMemberLoginFailure(String memberAccount);

    /** 管理员登录成功后重置失败次数 */
    void resetAdminLoginFailures(String adminAccount);

    /** 会员登录成功后重置失败次数 */
    void resetMemberLoginFailures(String memberAccount);

    /** 检查管理员账号是否已被锁定 */
    boolean isAdminAccountLocked(String adminAccount);

    /** 检查会员账号是否已被锁定 */
    boolean isMemberAccountLocked(String memberAccount);

    /** 检查管理员锁定是否已到期，到期则自动解锁 */
    boolean checkAndUnlockAdminAccount(String adminAccount);

    /** 检查会员锁定是否已到期，到期则自动解锁 */
    boolean checkAndUnlockMemberAccount(String memberAccount);
}
