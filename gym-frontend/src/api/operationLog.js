import request from './request'

/**
 * 分页查询操作日志
 * @param {Object} params - { operator, module, result, startDate, endDate, page, pageSize }
 */
export function getOperationLogs(params) {
    return request({
        url: '/api/operation-logs',
        method: 'get',
        params
    })
}

/**
 * 删除单条操作日志
 */
export function deleteOperationLog(id) {
    return request({
        url: `/api/operation-logs/${id}`,
        method: 'delete'
    })
}

/**
 * 清空全部操作日志
 */
export function clearOperationLogs() {
    return request({
        url: '/api/operation-logs/clear',
        method: 'delete'
    })
}
