import request from './request'

// 获取充值套餐列表
export function getRechargePackages() {
    return request({
        url: '/api/recharge/packages',
        method: 'get'
    })
}

// 会员充值续费
export function rechargeAndRenew(data) {
    return request({
        url: '/api/recharge/renew',
        method: 'post',
        data
    })
}

// 获取会员充值历史
export function getMemberRechargeHistory(memberAccount) {
    return request({
        url: `/api/recharge/history/${memberAccount}`,
        method: 'get'
    })
}

// 获取所有充值记录（管理员）
export function getAllRecharges() {
    return request({
        url: '/api/recharge/all',
        method: 'get'
    })
}

// 获取充值统计信息
export function getRechargeStatistics() {
    return request({
        url: '/api/recharge/statistics',
        method: 'get'
    })
}

// 获取成功充值记录（已到账）
export function getSuccessfulRecharges() {
    return request({
        url: '/api/recharge/successful',
        method: 'get'
    })
}
