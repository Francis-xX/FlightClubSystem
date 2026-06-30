package com.frankxie.mapper;

import com.frankxie.pojo.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 通知消息 Mapper 接口
 * 处理会员通知的增删查改，包括已读状态管理和未读数量统计
 */
@Mapper
@Repository
public interface NotificationMapper {

    /** 新增通知 */
    Integer insertNotification(Notification notification);

    /** 查询会员的所有通知 */
    List<Notification> findByMemberAccount(String memberAccount);

    /** 根据ID查询通知 */
    Notification findById(Integer id);

    /** 标记单条通知为已读 */
    Integer markAsRead(Integer id);

    /** 标记会员所有通知为已读 */
    Integer markAllAsRead(String memberAccount);

    /** 删除通知 */
    Integer deleteById(Integer id);

    /** 删除会员的所有通知 */
    Integer deleteByMemberAccount(String memberAccount);

    /** 获取会员未读通知数量 */
    Integer countUnreadByMemberAccount(String memberAccount);

    /** 测试通知表是否存在 */
    Integer testTableExists();
}
