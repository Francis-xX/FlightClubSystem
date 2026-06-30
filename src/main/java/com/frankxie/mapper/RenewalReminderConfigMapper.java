package com.frankxie.mapper;

import com.frankxie.pojo.RenewalReminderConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 续费提醒配置 Mapper 接口
 * 管理会员卡到期提醒的规则配置，支持多级提醒（如30天、7天、1天）
 */
@Mapper
public interface RenewalReminderConfigMapper {

    /** 查询所有提醒配置，按提前天数降序排列 */
    @Select("SELECT config_id, days_before, reminder_level, message_template, is_enabled, created_at, updated_at " +
            "FROM renewal_reminder_config ORDER BY days_before DESC")
    @Results(id = "configMap", value = {
            @Result(property = "configId", column = "config_id"),
            @Result(property = "daysBefore", column = "days_before"),
            @Result(property = "reminderLevel", column = "reminder_level"),
            @Result(property = "messageTemplate", column = "message_template"),
            @Result(property = "isEnabled", column = "is_enabled"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    List<RenewalReminderConfig> findAll();

    /** 更新提醒配置 */
    @Update("UPDATE renewal_reminder_config SET days_before=#{daysBefore}, reminder_level=#{reminderLevel}, " +
            "message_template=#{messageTemplate}, is_enabled=#{isEnabled} WHERE config_id=#{configId}")
    int update(RenewalReminderConfig config);
}
