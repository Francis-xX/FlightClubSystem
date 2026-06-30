import request from './request'

/**
 * 通知管理API
 */

// 获取会员通知
export function getMemberNotifications(memberAccount) {
    return request({
        url: `/api/notifications/member/${memberAccount}`,
        method: 'get'
    })
}

// 标记通知为已读
export function markNotificationAsRead(id) {
    return request({
        url: `/api/notifications/${id}/read`,
        method: 'put'
    })
}

// 标记所有通知为已读
export function markAllNotificationsAsRead(memberAccount) {
    return request({
        url: `/api/notifications/member/${memberAccount}/read-all`,
        method: 'put'
    })
}

// 获取未读通知数量
export function getUnreadNotificationCount(memberAccount) {
    return request({
        url: `/api/notifications/member/${memberAccount}/unread-count`,
        method: 'get'
    })
}

// 创建通知（用于测试）
export function createNotification(data) {
    return request({
        url: '/api/notifications',
        method: 'post',
        data
    })
}
