package com.frankxie.pojo;

/**
 * 系统设置实体类
 * 存储健身房管理系统的全局配置项，管理员可在后台调整这些参数
 */
public class Settings {
    private Integer id;
    private String gymName;                  // 俱乐部名称
    private String contactEmail;             // 联系邮箱
    private String contactPhone;             // 联系电话
    private Integer defaultMembershipDays;   // 默认会员有效期（天）
    private Boolean allowSelfRegister;       // 是否允许会员自助注册
    private Integer maxLoginAttempts;        // 最大登录失败次数（超过则锁定）
    private Boolean enableLogging;           // 是否启用详细操作日志

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getGymName() { return gymName; }
    public void setGymName(String gymName) { this.gymName = gymName; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public Integer getDefaultMembershipDays() { return defaultMembershipDays; }
    public void setDefaultMembershipDays(Integer defaultMembershipDays) { this.defaultMembershipDays = defaultMembershipDays; }

    public Boolean getAllowSelfRegister() { return allowSelfRegister; }
    public void setAllowSelfRegister(Boolean allowSelfRegister) { this.allowSelfRegister = allowSelfRegister; }

    public Integer getMaxLoginAttempts() { return maxLoginAttempts; }
    public void setMaxLoginAttempts(Integer maxLoginAttempts) { this.maxLoginAttempts = maxLoginAttempts; }

    public Boolean getEnableLogging() { return enableLogging; }
    public void setEnableLogging(Boolean enableLogging) { this.enableLogging = enableLogging; }
}
