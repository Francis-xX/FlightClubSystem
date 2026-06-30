package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Notification;
import com.frankxie.service.NotificationService;
import com.frankxie.task.MembershipExpiryNotificationTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知API控制器
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationApiController.class);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private MembershipExpiryNotificationTask expiryNotificationTask;

    /**
     * 获取会员的所有通知
     */
    @GetMapping("/member/{memberAccount}")
    public Result<List<Notification>> getMemberNotifications(@PathVariable String memberAccount) {
        try {
            logger.info("Fetching notifications for member: {}", memberAccount);
            List<Notification> notifications = notificationService.findByMemberAccount(memberAccount);
            return Result.success(notifications);
        } catch (Exception e) {
            logger.error("Error fetching notifications for member: {}", memberAccount, e);
            return Result.error("获取通知失败");
        }
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Integer id) {
        try {
            logger.info("Marking notification as read: {}", id);
            boolean success = notificationService.markAsRead(id);
            if (success) {
                return Result.success("标记成功");
            } else {
                return Result.error("标记失败");
            }
        } catch (Exception e) {
            logger.error("Error marking notification as read: {}", id, e);
            return Result.error("标记失败");
        }
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/member/{memberAccount}/read-all")
    public Result<Void> markAllAsRead(@PathVariable String memberAccount) {
        try {
            logger.info("Marking all notifications as read for member: {}", memberAccount);
            boolean success = notificationService.markAllAsRead(memberAccount);
            if (success) {
                return Result.success("全部标记为已读");
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            logger.error("Error marking all notifications as read for member: {}", memberAccount, e);
            return Result.error("操作失败");
        }
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/member/{memberAccount}/unread-count")
    public Result<Integer> getUnreadCount(@PathVariable String memberAccount) {
        try {
            Integer count = notificationService.countUnreadByMemberAccount(memberAccount);
            return Result.success(count);
        } catch (Exception e) {
            logger.error("Error getting unread count for member: {}", memberAccount, e);
            return Result.error("获取未读数量失败");
        }
    }

    /**
     * 创建新通知（用于测试）
     */
    @PostMapping
    public Result<Void> createNotification(@RequestBody Notification notification) {
        try {
            logger.info("Creating notification for member: {}", notification.getMemberAccount());
            boolean success = notificationService.addNotification(notification);
            if (success) {
                return Result.success("通知创建成功");
            } else {
                return Result.error("通知创建失败");
            }
        } catch (Exception e) {
            logger.error("Error creating notification", e);
            return Result.error("通知创建失败");
        }
    }

    /**
     * 发送到期提醒给指定会员
     */
    @PostMapping("/send-expiry-reminder/{memberAccount}")
    public Result<Void> sendExpiryReminder(@PathVariable String memberAccount) {
        try {
            logger.info("Sending expiry reminder to member: {}", memberAccount);

            // 创建到期提醒通知
            Notification notification = new Notification(
                    "warning",
                    "会员卡即将到期",
                    "您的会员卡即将到期，请及时续费以继续享受健身服务。",
                    memberAccount);

            boolean success = notificationService.addNotification(notification);
            if (success) {
                return Result.success("提醒发送成功");
            } else {
                return Result.error("提醒发送失败");
            }
        } catch (Exception e) {
            logger.error("Error sending expiry reminder to member: {}", memberAccount, e);
            return Result.error("提醒发送失败");
        }
    }

    /**
     * 手动触发会员卡到期检查（用于测试）
     */
    @PostMapping("/check-expiry")
    public Result<Void> triggerExpiryCheck() {
        try {
            logger.info("Manually triggering membership expiry check");
            expiryNotificationTask.manualCheck();
            return Result.success("到期检查已执行，请查看通知列表");
        } catch (Exception e) {
            logger.error("Error triggering expiry check", e);
            return Result.error("执行失败");
        }
    }
}
