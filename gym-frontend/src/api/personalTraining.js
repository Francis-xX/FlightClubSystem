import request from './request'

export function getCoachList() {
    return request({
        url: '/api/personal-training/coaches',
        method: 'get'
    })
}

export function getAllPersonalTrainingAppointments() {
    return request({
        url: '/api/personal-training/appointments',
        method: 'get'
    })
}

export function getMemberPersonalTrainingAppointments(memberAccount) {
    return request({
        url: `/api/personal-training/appointments/member/${memberAccount}`,
        method: 'get'
    })
}

export function createPersonalTrainingAppointment(data) {
    return request({
        url: '/api/personal-training/appointments',
        method: 'post',
        data
    })
}

export function updatePersonalTrainingAppointment(appointmentId, data) {
    return request({
        url: `/api/personal-training/appointments/${appointmentId}`,
        method: 'put',
        data
    })
}

export function updatePersonalTrainingAppointmentStatus(appointmentId, status) {
    return request({
        url: `/api/personal-training/appointments/${appointmentId}/status`,
        method: 'put',
        params: { status }
    })
}

export function deletePersonalTrainingAppointment(appointmentId) {
    return request({
        url: `/api/personal-training/appointments/${appointmentId}`,
        method: 'delete'
    })
}
