package com.frankxie.service;

import com.frankxie.pojo.RenewalReminderConfig;

import java.util.List;

/**
 * 续费提醒配置服务接口
 * 提供到期提醒规则的查询和批量更新功能
 */
public interface RenewalReminderConfigService {
    /** 查询所有提醒配置 */
    List<RenewalReminderConfig> findAll();

    /** 批量更新提醒配置 */
    boolean batchUpdate(List<RenewalReminderConfig> configs);
}
