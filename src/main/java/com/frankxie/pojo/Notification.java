package com.frankxie.pojo;

import java.util.Date;

/**
 * 通知消息实体类
 *
 * 系统需要在各种场景下给会员发送通知消息，比如：
 * - 会员卡即将到期的续费提醒
 * - 课程报名成功的确认通知
 * - 私教预约状态变更的通知
 * - 系统公告和活动推送
 *
 * 每条通知都有一个已读/未读状态（isRead），前端会根据这个字段展示未读消息数量的角标，
 * 提醒会员有新消息需要查看。会员点开通知后，isRead 会被标记为 true。
 *
 * 通知类型（notificationType）用来区分不同场景的通知，
 * 前端可以根据类型用不同的图标或颜色来展示，增强视觉区分度。
 */
public class Notification {

    // 通知ID，主键自增
    private Integer id;
    // 通知类型：续费提醒、课程通知、系统公告等
    private String notificationType;
    // 通知标题，简短描述通知内容
    private String title;
    // 通知正文，详细的消息内容
    private String message;
    // 接收通知的会员账号。如果为空则表示是面向所有人的系统公告
    private String memberAccount;
    // 通知创建时间
    private Date createTime;
    // 是否已读：false-未读（默认），true-已读
    private Boolean isRead;

    public Notification() {
    }

    /**
     * 快捷构造器，创建通知时使用。
     * 默认创建时间为当前时间，已读状态为未读。
     */
    public Notification(String notificationType, String title, String message, String memberAccount) {
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.memberAccount = memberAccount;
        this.createTime = new Date();
        this.isRead = false;
    }

    // ==================== Getter / Setter ====================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMemberAccount() {
        return memberAccount;
    }

    public void setMemberAccount(String memberAccount) {
        this.memberAccount = memberAccount;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    /**
     * 兼容旧版命名的 setter，内部委托给 setTitle
     */
    public void setNotificationTitle(String title) {
        this.title = title;
    }

    /**
     * 兼容旧版命名的 setter，内部委托给 setMessage
     */
    public void setNotificationContent(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", notificationType='" + notificationType + '\'' +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", memberAccount=" + memberAccount +
                ", createTime=" + createTime +
                ", isRead=" + isRead +
                '}';
    }
}