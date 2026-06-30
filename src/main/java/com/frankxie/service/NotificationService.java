package com.frankxie.service;

import com.frankxie.pojo.Notification;
import java.util.List;
import java.util.Map;

/**
 * 通知消息服务接口
 * 提供通知的增删查、已读状态管理及格式转换功能
 */
public interface NotificationService {

    /** 新增通知 */
    boolean addNotification(Notification notification);

    /** 查询会员的所有通知 */
    List<Notification> findByMemberAccount(String memberAccount);

    /** 根据ID查询通知 */
    Notification findById(Integer id);

    /** 标记单条通知为已读 */
    boolean markAsRead(Integer id);

    /** 标记会员所有通知为已读 */
    boolean markAllAsRead(String memberAccount);

    /** 删除通知 */
    boolean deleteById(Integer id);

    /** 删除会员的所有通知 */
    boolean deleteByMemberAccount(String memberAccount);

    /** 获取会员未读通知数量 */
    Integer countUnreadByMemberAccount(String memberAccount);

    /** 将通知列表转换为前端所需的格式 */
    List<Map<String, Object>> convertNotificationsForFrontend(List<Notification> notifications);
}
