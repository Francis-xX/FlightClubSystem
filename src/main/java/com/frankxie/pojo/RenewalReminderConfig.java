package com.frankxie.pojo;

import java.util.Date;

/**
 * 续费提醒配置实体类
 * 管理员可以配置在会员卡到期前多少天发送提醒，以及提醒消息的模板
 */
public class RenewalReminderConfig {
    private Integer configId;           // 配置ID
    private Integer daysBefore;         // 提前几天发送提醒
    private String reminderLevel;       // 提醒级别：普通/紧急
    private String messageTemplate;     // 消息模板，支持占位符替换
    private Integer isEnabled;          // 是否启用：1-启用 0-禁用
    private Date createdAt;
    private Date updatedAt;

    public Integer getConfigId() { return configId; }
    public void setConfigId(Integer configId) { this.configId = configId; }

    public Integer getDaysBefore() { return daysBefore; }
    public void setDaysBefore(Integer daysBefore) { this.daysBefore = daysBefore; }

    public String getReminderLevel() { return reminderLevel; }
    public void setReminderLevel(String reminderLevel) { this.reminderLevel = reminderLevel; }

    public String getMessageTemplate() { return messageTemplate; }
    public void setMessageTemplate(String messageTemplate) { this.messageTemplate = messageTemplate; }

    public Integer getIsEnabled() { return isEnabled; }
    public void setIsEnabled(Integer isEnabled) { this.isEnabled = isEnabled; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
