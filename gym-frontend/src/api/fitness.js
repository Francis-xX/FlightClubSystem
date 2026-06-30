import request from './request'

// ===== 健身记录 API =====

export function getFitnessRecords(memberAccount) {
    return request({ url: `/api/fitness/member/${memberAccount}`, method: 'get' })
}

export function getAllLatestFitnessRecords() {
    return request({ url: '/api/fitness/latest-all', method: 'get' })
}

export function addFitnessRecord(data) {
    return request({ url: '/api/fitness', method: 'post', data })
}

export function updateFitnessRecord(recordId, data) {
    return request({ url: `/api/fitness/${recordId}`, method: 'put', data })
}

export function deleteFitnessRecord(recordId) {
    return request({ url: `/api/fitness/${recordId}`, method: 'delete' })
}

// ===== 财务记录 API =====

export function getFinanceRecords() {
    return request({ url: '/api/finance', method: 'get' })
}

export function getFinanceByRange(startDate, endDate) {
    return request({ url: '/api/finance/range', method: 'get', params: { startDate, endDate } })
}

export function getMonthlyStatistics() {
    return request({ url: '/api/finance/monthly', method: 'get' })
}

export function getCategoryStatistics(startDate, endDate) {
    return request({ url: '/api/finance/category', method: 'get', params: { startDate, endDate } })
}

export function getFinanceSummary(startDate, endDate) {
    return request({ url: '/api/finance/summary', method: 'get', params: { startDate, endDate } })
}

export function addFinanceRecord(data) {
    return request({ url: '/api/finance', method: 'post', data })
}

export function deleteFinanceRecord(recordId) {
    return request({ url: `/api/finance/${recordId}`, method: 'delete' })
}

export function syncRechargeToFinance() {
    return request({ url: '/api/finance/sync-recharge', method: 'post' })
}
