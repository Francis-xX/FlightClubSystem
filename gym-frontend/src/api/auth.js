import request from './request'

// 管理员登录
export function adminLogin(data) {
    return request({
        url: '/api/auth/admin/login',
        method: 'post',
        data
    })
}

// 会员登录
export function userLogin(data) {
    return request({
        url: '/api/auth/user/login',
        method: 'post',
        data
    })
}

// 退出登录
export function logout() {
    return request({
        url: '/api/auth/logout',
        method: 'post'
    })
}

// 获取当前用户信息
export function getCurrentUser() {
    return request({
        url: '/api/auth/current',
        method: 'get'
    })
}
