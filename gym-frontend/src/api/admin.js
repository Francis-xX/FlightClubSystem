import request from './request'

// 获取统计数据
export function getStatistics() {
    return request({
        url: '/api/auth/admin/statistics',
        method: 'get'
    })
}

// 获取图表数据
export function getChartData() {
    return request({
        url: '/api/admin/chart-data',
        method: 'get'
    })
}

// 获取管理员信息
export function getAdminProfile() {
    return request({
        url: '/api/admin/profile',
        method: 'get'
    })
}

// 更新管理员信息
export function updateAdminProfile(data) {
    return request({
        url: '/api/admin/profile',
        method: 'put',
        data
    })
}

// 修改密码
export function changePassword(data) {
    return request({
        url: '/api/admin/change-password',
        method: 'post',
        data
    })
}

// 获取系统设置
export function getSettings() {
    return request({
        url: '/api/admin/settings',
        method: 'get'
    })
}

// 保存系统设置
export function saveSettings(data) {
    return request({
        url: '/api/admin/settings',
        method: 'post',
        data
    })
}

// ========== ID修改相关API ==========

// 修改员工账号
export function updateEmployeeAccount(oldAccount, newAccount) {
    return request({
        url: `/api/employees/${oldAccount}/change-account`,
        method: 'put',
        params: { newAccount }
    })
}

// 修改器材ID
export function updateEquipmentId(oldId, newId) {
    return request({
        url: `/api/equipment/${oldId}/change-id`,
        method: 'put',
        params: { newId }
    })
}

// 修改课程ID
export function updateClassId(oldId, newId) {
    return request({
        url: `/api/classes/${oldId}/change-id`,
        method: 'put',
        params: { newId }
    })
}

// 获取教练评分排行榜
export function getCoachRanking() {
    return request({
        url: '/api/class-reviews/coach-ranking',
        method: 'get'
    })
}

// 获取差评预警列表
export function getLowScoreAlerts(threshold = 2) {
    return request({
        url: '/api/class-reviews/low-score-alerts',
        method: 'get',
        params: { threshold }
    })
}
