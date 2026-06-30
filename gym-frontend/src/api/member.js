import request from './request'

// 获取所有会员
export function getMemberList() {
    return request({
        url: '/api/members',
        method: 'get'
    })
}

// 根据会员账号查询
export function getMemberByAccount(memberAccount) {
    return request({
        url: `/api/members/${memberAccount}`,
        method: 'get'
    })
}

// 添加会员
export function addMember(data) {
    return request({
        url: '/api/members',
        method: 'post',
        data
    })
}

// 更新会员信息
export function updateMember(memberAccount, data) {
    return request({
        url: `/api/members/${memberAccount}`,
        method: 'put',
        data
    })
}

// 删除会员
export function deleteMember(memberAccount) {
    return request({
        url: `/api/members/${memberAccount}`,
        method: 'delete'
    })
}

// 获取即将到期的会员
export function getExpiringMembers(days) {
    return request({
        url: '/api/members/expiring',
        method: 'get',
        params: { days }
    })
}

// 发送到期提醒
export function sendReminder(memberAccount) {
    return request({
        url: `/api/notifications/send-expiry-reminder/${memberAccount}`,
        method: 'post'
    })
}

// 批量发送到期提醒
export function sendBatchReminders(memberAccounts) {
    return request({
        url: '/api/members/sendBatchReminders',
        method: 'post',
        data: { memberAccounts }
    })
}
