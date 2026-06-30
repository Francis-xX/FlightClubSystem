import request from './request'

// 获取所有器材
export function getEquipmentList() {
    return request({
        url: '/api/equipment',
        method: 'get'
    })
}

// 添加器材
export function addEquipment(data) {
    return request({
        url: '/api/equipment',
        method: 'post',
        data
    })
}

// 更新器材信息
export function updateEquipment(equipmentId, data) {
    return request({
        url: `/api/equipment/${equipmentId}`,
        method: 'put',
        data
    })
}

// 删除器材
export function deleteEquipment(equipmentId) {
    return request({
        url: `/api/equipment/${equipmentId}`,
        method: 'delete'
    })
}
