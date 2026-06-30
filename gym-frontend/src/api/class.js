import request from './request'

/**
 * 课程管理API
 */

// 获取所有课程
export function getAllClasses() {
    return request({
        url: '/api/classes',
        method: 'get'
    })
}

// 别名：getClassList (为了兼容ClassList.vue)
export const getClassList = getAllClasses

// 获取课程详情
export function getClassById(classId) {
    return request({
        url: `/api/classes/${classId}`,
        method: 'get'
    })
}

// 添加课程
export function addClass(data) {
    return request({
        url: '/api/classes',
        method: 'post',
        data
    })
}

// 更新课程
export function updateClass(classId, data) {
    return request({
        url: `/api/classes/${classId}`,
        method: 'put',
        data
    })
}

// 删除课程
export function deleteClass(classId) {
    return request({
        url: `/api/classes/${classId}`,
        method: 'delete'
    })
}

/**
 * 课程订单API
 */

// 获取所有课程订单
export function getAllClassOrders() {
    return request({
        url: '/api/class-orders',
        method: 'get'
    })
}

// 获取会员的课程订单
export function getMemberClassOrders(memberAccount) {
    return request({
        url: `/api/class-orders/member/${memberAccount}`,
        method: 'get'
    })
}

// 获取特定课程的报名会员列表
export function getClassEnrollments(classId) {
    return request({
        url: `/api/class-orders/class/${classId}`,
        method: 'get'
    })
}

// 报名课程
export function applyForClass(data) {
    return request({
        url: '/api/class-orders',
        method: 'post',
        data
    })
}

// 取消课程报名
export function cancelClassOrder(orderId) {
    return request({
        url: `/api/class-orders/${orderId}`,
        method: 'delete'
    })
}

// 标记课程为已完成
export function completeClassOrder(orderId) {
    return request({
        url: `/api/class-orders/${orderId}/complete`,
        method: 'put'
    })
}

// 获取会员课程统计
export function getMemberClassStats(memberAccount) {
    return request({
        url: `/api/class-orders/member/${memberAccount}/stats`,
        method: 'get'
    })
}

// 提交课程评价
export function submitClassReview(orderId, data) {
    return request({
        url: `/api/class-orders/${orderId}/review`,
        method: 'post',
        data
    })
}

// 获取会员历史评价
export function getMemberClassReviews(memberAccount) {
    return request({
        url: `/api/class-reviews/member/${memberAccount}`,
        method: 'get'
    })
}
