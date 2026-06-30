package com.frankxie.task;

import com.frankxie.pojo.Member;
import com.frankxie.pojo.Notification;
import com.frankxie.service.MemberService;
import com.frankxie.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员卡到期提醒定时任务（增强版）
 * 从数据库读取提醒配置，支持多档提醒、动态模板
 */
@Component
public class MembershipExpiryNotificationTask {

    private static final Logger logger = LoggerFactory.getLogger(MembershipExpiryNotificationTask.class);

    @Autowired
    private MemberService memberService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkMembershipExpiry() {
        logger.info("开始执行会员卡到期检查任务（增强版）...");
        try {
            // 从数据库加载提醒配置
            List<Map<String, Object>> configs = loadReminderConfigs();
            if (configs.isEmpty()) {
                logger.warn("未找到有效的提醒配置，使用默认配置");
                configs = getDefaultConfigs();
            }

            List<Member> allMembers = memberService.findAll();
            LocalDate now = LocalDate.now();
            int notificationCount = 0;

            for (Member member : allMembers) {
                Date cardEndDate = member.getCardExpireDate();
                if (cardEndDate == null) continue;

                LocalDate expiryDate = cardEndDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                long daysUntilExpiry = ChronoUnit.DAYS.between(now, expiryDate);

                for (Map<String, Object> config : configs) {
                    int daysBefore = ((Number) config.get("days_before")).intValue();
                    if (daysUntilExpiry != daysBefore) continue;

                    // 检查今天是否已经发过该类型通知（防重复）
                    if (alreadySentToday(member.getMemberAccount(), daysBefore)) {
                        logger.debug("今天已对会员 {} 发送过 {}天 提醒，跳过", member.getMemberAccount(), daysBefore);
                        continue;
                    }

                    String level    = (String) config.get("reminder_level");
                    String template = (String) config.get("message_template");
                    String message  = template
                            .replace("{name}",       member.getMemberName())
                            .replace("{days}",       String.valueOf(daysBefore))
                            .replace("{expireDate}", expiryDate.toString())
                            .replace("{cardClass}",  member.getCardClass() != null ? member.getCardClass() : "");

                    String title = daysBefore == 0 ? "会员卡今日到期"
                            : (daysBefore <= 3 ? "紧急：会员卡即将到期" : "会员卡到期提醒");

                    Notification notification = new Notification(level, title, message, member.getMemberAccount());
                    notificationService.addNotification(notification);
                    notificationCount++;
                    logger.info("发送 {}天 到期提醒给会员: {}", daysBefore, member.getMemberAccount());
                    break; // 每个会员每天只匹配一条配置
                }

                // 已过期处理
                if (daysUntilExpiry < 0 && daysUntilExpiry >= -3) {
                    if (!alreadySentToday(member.getMemberAccount(), (int) daysUntilExpiry)) {
                        Notification notification = new Notification(
                                "danger",
                                "会员卡已过期",
                                "尊敬的" + member.getMemberName() + "会员，您的会员卡已于 " + expiryDate +
                                        " 过期，请尽快办理续费手续，以继续享受俱乐部服务。",
                                member.getMemberAccount());
                        notificationService.addNotification(notification);
                        notificationCount++;
                    }
                }
            }

            logger.info("会员卡到期检查任务完成，共发送 {} 条通知", notificationCount);
        } catch (Exception e) {
            logger.error("执行会员卡到期检查任务时发生错误", e);
        }
    }

    /** 从数据库加载提醒配置 */
    private List<Map<String, Object>> loadReminderConfigs() {
        try {
            return jdbcTemplate.queryForList(
                    "SELECT days_before, reminder_level, message_template FROM renewal_reminder_config WHERE is_enabled=1 ORDER BY days_before DESC");
        } catch (Exception e) {
            logger.warn("加载提醒配置失败，使用默认配置: {}", e.getMessage());
            return getDefaultConfigs();
        }
    }

    /** 检查今天是否已对该会员发送过指定天数的提醒 */
    private boolean alreadySentToday(String memberAccount, int daysBefore) {
        try {
            String keyword = daysBefore >= 0 ? daysBefore + "天" : "已过期";
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM notification " +
                    "WHERE member_account=? AND DATE(create_time)=CURDATE() AND (title LIKE '%到期%' OR title LIKE '%过期%') AND message LIKE ?",
                    Integer.class, memberAccount, "%" + keyword + "%");
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** 默认提醒配置（数据库表不存在时兜底） */
    private List<Map<String, Object>> getDefaultConfigs() {
        return List.of(
                Map.of("days_before", 30, "reminder_level", "info",    "message_template", "尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请注意安排续费时间。"),
                Map.of("days_before", 7,  "reminder_level", "warning", "message_template", "尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期！请尽快办理续费手续。"),
                Map.of("days_before", 1,  "reminder_level", "danger",  "message_template", "紧急提醒！{name}会员，您的会员卡明天（{expireDate}）到期！请今天务必办理续费。")
        );
    }

    /** 手动触发检查（用于测试） */
    public void manualCheck() {
        logger.info("手动触发会员卡到期检查...");
        checkMembershipExpiry();
    }
}
