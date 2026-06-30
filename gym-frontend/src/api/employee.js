import request from './request'

// 获取所有员工
export function getEmployeeList() {
    return request({
        url: '/api/employees',
        method: 'get'
    })
}

// 添加员工
export function addEmployee(data) {
    return request({
        url: '/api/employees',
        method: 'post',
        data
    })
}

// 更新员工信息
export function updateEmployee(employeeId, data) {
    return request({
        url: `/api/employees/${employeeId}`,
        method: 'put',
        data
    })
}

// 删除员工
export function deleteEmployee(employeeId) {
    return request({
        url: `/api/employees/${employeeId}`,
        method: 'delete'
    })
}
