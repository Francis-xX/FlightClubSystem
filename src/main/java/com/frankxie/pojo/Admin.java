package com.frankxie.pojo;

import java.io.Serializable;
import java.util.Date;

/**
 * 管理员实体类
 *
 * 这个类对应数据库中的管理员表，存储的是系统管理员的基本信息。
 * 管理员和普通会员是两套独立的用户体系，管理员拥有系统的全部管理权限，
 * 包括会员管理、教练管理、课程管理、财务报表查看等。
 *
 * 为了防止暴力破解密码，我加入了登录失败次数统计和账号锁定机制：
 * - 每次登录失败，loginFails 加 1
 * - 连续失败达到阈值（通常是5次），账号会被锁定（isLocked = true）
 * - 锁定后记录锁定时间 lockTime，超过一定时间后自动解锁
 *
 * 实现了 Serializable 接口是为了支持分布式会话共享（虽然当前项目用不到，但留着也无妨）。
 */
public class Admin implements Serializable {

    // 序列化版本号，保证在类结构变化时反序列化的兼容性
    private static final long serialVersionUID = 1L;

    // 管理员账号，作为主键使用，登录时输入的就是这个
    private String adminAccount;
    // 管理员密码，存储的是加密后的密文（注意：永远不要明文存储密码）
    private String adminPassword;
    // 管理员姓名，用于前端展示，比如"欢迎回来，张管理"
    private String adminName;
    // 性别
    private String adminGender;
    // 年龄
    private Integer adminAge;
    // 联系电话
    private String adminPhone;
    // 连续登录失败次数，用于暴力破解防护
    private Integer loginFails;
    // 账号是否被锁定。锁定后该账号无法登录，需要等待自动解锁或由超级管理员手动解锁
    private Boolean isLocked;
    // 账号锁定的时间点，用于计算是否已经过了锁定期
    private Date lockTime;

    /**
     * 默认构造器，初始化安全相关字段的默认值。
     * 新创建的管理员账号默认是未锁定状态，失败次数为0。
     */
    public Admin() {
        this.loginFails = 0;
        this.isLocked = false;
        this.lockTime = null;
    }

    public String getAdminAccount() { return adminAccount; }
    public void setAdminAccount(String adminAccount) { this.adminAccount = adminAccount; }

    public String getAdminPassword() { return adminPassword; }
    public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }

    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }

    public String getAdminGender() { return adminGender; }
    public void setAdminGender(String adminGender) { this.adminGender = adminGender; }

    public Integer getAdminAge() { return adminAge; }
    public void setAdminAge(Integer adminAge) { this.adminAge = adminAge; }

    public String getAdminPhone() { return adminPhone; }
    public void setAdminPhone(String adminPhone) { this.adminPhone = adminPhone; }

    public Integer getLoginFails() { return loginFails; }
    public void setLoginFails(Integer loginFails) { this.loginFails = loginFails; }

    public Boolean getIsLocked() { return isLocked; }
    public void setIsLocked(Boolean isLocked) { this.isLocked = isLocked; }

    public Date getLockTime() { return lockTime; }
    public void setLockTime(Date lockTime) { this.lockTime = lockTime; }

    /**
     * toString 中故意不包含密码字段，避免日志中泄露敏感信息
     */
    @Override
    public String toString() {
        return "Admin{adminAccount=" + adminAccount +
                ", adminName=" + adminName +
                ", adminGender=" + adminGender +
                ", adminAge=" + adminAge +
                ", adminPhone=" + adminPhone +
                ", loginFails=" + loginFails +
                ", isLocked=" + isLocked + '}';
    }
}
