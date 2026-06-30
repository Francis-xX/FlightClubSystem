package com.frankxie.service.impl;

import com.frankxie.mapper.NotificationMapper;
import com.frankxie.pojo.Notification;
import com.frankxie.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 通知服务实现类
 * 处理通知消息的发送、查询、已读状态管理等业务逻辑
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    public boolean addNotification(Notification notification) {
        try {
            if (notification.getCreateTime() == null) {
                notification.setCreateTime(new Date());
            }
            if (notification.getIsRead() == null) {
                notification.setIsRead(false);
            }
            return notificationMapper.insertNotification(notification) > 0;
        } catch (Exception e) {
            logger.error("添加通知失败", e);
            return false;
        }
    }

    @Override
    public List<Notification> findByMemberAccount(String memberAccount) {
        try {
            return notificationMapper.findByMemberAccount(memberAccount);
        } catch (Exception e) {
            logger.error("查询会员通知失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public Notification findById(Integer id) {
        try {
            return notificationMapper.findById(id);
        } catch (Exception e) {
            logger.error("查询通知失败", e);
            return null;
        }
    }

    @Override
    public boolean markAsRead(Integer id) {
        try {
            return notificationMapper.markAsRead(id) > 0;
        } catch (Exception e) {
            logger.error("标记通知为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean markAllAsRead(String memberAccount) {
        try {
            return notificationMapper.markAllAsRead(memberAccount) > 0;
        } catch (Exception e) {
            logger.error("标记会员所有通知为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try {
            return notificationMapper.deleteById(id) > 0;
        } catch (Exception e) {
            logger.error("删除通知失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteByMemberAccount(String memberAccount) {
        try {
            return notificationMapper.deleteByMemberAccount(memberAccount) > 0;
        } catch (Exception e) {
            logger.error("删除会员所有通知失败", e);
            return false;
        }
    }

    @Override
    public Integer countUnreadByMemberAccount(String memberAccount) {
        try {
            return notificationMapper.countUnreadByMemberAccount(memberAccount);
        } catch (Exception e) {
            logger.error("获取会员未读通知数量失败", e);
            return 0;
        }
    }

    @Override
    public List<Map<String, Object>> convertNotificationsForFrontend(List<Notification> notifications) {
        List<Map<String, Object>> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        if (notifications != null) {
            for (Notification notification : notifications) {
                Map<String, Object> notificationMap = new HashMap<>();
                notificationMap.put("id", notification.getId());
                notificationMap.put("type", notification.getNotificationType());
                notificationMap.put("title", notification.getTitle());
                notificationMap.put("message", notification.getMessage());
                notificationMap.put("date", sdf.format(notification.getCreateTime()));
                notificationMap.put("read", notification.getIsRead());

                result.add(notificationMap);
            }
        }

        return result;
    }
}