import request from './request'

// ========================================
// 考勤管理 API
// ========================================

// 打卡上班
export function checkIn(employeeAccount) {
    return request({
        url: `/admin/attendance/check-in/${employeeAccount}`,
        method: 'post'
    })
}

// 打卡下班
export function checkOut(employeeAccount) {
    return request({
        url: `/admin/attendance/check-out/${employeeAccount}`,
        method: 'post'
    })
}

// 查询所有考勤记录
export function getAttendanceList() {
    return request({
        url: '/admin/attendance/all',
        method: 'get'
    })
}

// 根据员工账号查询考勤记录
export function getEmployeeAttendance(employeeAccount) {
    return request({
        url: `/admin/attendance/employee/${employeeAccount}`,
        method: 'get'
    })
}

// 根据日期范围查询考勤记录
export function getAttendanceByDateRange(startDate, endDate) {
    return request({
        url: '/admin/attendance/range',
        method: 'get',
        params: { startDate, endDate }
    })
}

// 根据员工和日期范围查询
export function getEmployeeAttendanceByDateRange(employeeAccount, startDate, endDate) {
    return request({
        url: `/admin/attendance/employee/${employeeAccount}/range`,
        method: 'get',
        params: { startDate, endDate }
    })
}

// 获取员工某天的考勤记录
export function getAttendanceByDate(employeeAccount, date) {
    return request({
        url: `/admin/attendance/employee/${employeeAccount}/date/${date}`,
        method: 'get'
    })
}

// 新建考勤记录
export function createAttendance(data) {
    return request({
        url: '/admin/attendance',
        method: 'post',
        data
    })
}

// 更新考勤记录
export function updateAttendance(attendanceId, data) {
    return request({
        url: `/admin/attendance/${attendanceId}`,
        method: 'put',
        data
    })
}

// 删除考勤记录
export function deleteAttendance(attendanceId) {
    return request({
        url: `/admin/attendance/${attendanceId}`,
        method: 'delete'
    })
}

// 获取月度统计
export function getMonthlyStats(employeeAccount, year, month) {
    return request({
        url: `/admin/attendance/stats/monthly/${employeeAccount}/${year}/${month}`,
        method: 'get'
    })
}

// 获取出勤率
export function getAttendanceRate(employeeAccount, year, month) {
    return request({
        url: `/admin/attendance/rate/${employeeAccount}/${year}/${month}`,
        method: 'get'
    })
}

// 获取所有员工的月度统计
export function getAllMonthlyStats(year, month) {
    return request({
        url: `/admin/attendance/stats/all/${year}/${month}`,
        method: 'get'
    })
}

// ========================================
// 教练资质审核 API
// ========================================

// 添加教练资质
export function addCoachCertification(data) {
    return request({
        url: '/admin/coach-certification',
        method: 'post',
        data
    })
}

// 查询所有资质
export function getCertificationList() {
    return request({
        url: '/admin/coach-certification/all',
        method: 'get'
    })
}

// 根据员工账号查询资质
export function getEmployeeCertifications(employeeAccount) {
    return request({
        url: `/admin/coach-certification/employee/${employeeAccount}`,
        method: 'get'
    })
}

// 根据审核状态查询
export function getCertificationsByStatus(reviewStatus) {
    return request({
        url: `/admin/coach-certification/status/${reviewStatus}`,
        method: 'get'
    })
}

// 查询待审核的资质
export function getPendingCertifications() {
    return request({
        url: '/admin/coach-certification/pending',
        method: 'get'
    })
}

// 根据资质ID查询
export function getCertificationById(certificationId) {
    return request({
        url: `/admin/coach-certification/${certificationId}`,
        method: 'get'
    })
}

// 更新资质信息
export function updateCoachCertification(certificationId, data) {
    return request({
        url: `/admin/coach-certification/${certificationId}`,
        method: 'put',
        data
    })
}

// 审核资质
export function reviewCertification(certificationId, reviewStatus, reviewerAccount, reviewRemarks) {
    return request({
        url: `/admin/coach-certification/${certificationId}/review`,
        method: 'post',
        params: { reviewStatus, reviewerAccount, reviewRemarks }
    })
}

// 删除资质
export function deleteCertification(certificationId) {
    return request({
        url: `/admin/coach-certification/${certificationId}`,
        method: 'delete'
    })
}

// 查询即将过期的资质
export function getExpiringCertifications() {
    return request({
        url: '/admin/coach-certification/expiring',
        method: 'get'
    })
}

// 查询已过期的资质
export function getExpiredCertifications() {
    return request({
        url: '/admin/coach-certification/expired',
        method: 'get'
    })
}

// 获取教练的资质统计
export function getCertificationStats(employeeAccount) {
    return request({
        url: `/admin/coach-certification/stats/${employeeAccount}`,
        method: 'get'
    })
}

// 获取所有教练的资质统计
export function getAllCertificationStats() {
    return request({
        url: '/admin/coach-certification/stats/all',
        method: 'get'
    })
}
