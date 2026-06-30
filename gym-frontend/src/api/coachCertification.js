import request from './request'

export function getCoachCertificationList() {
    return request({
        url: '/api/coach-certifications',
        method: 'get'
    })
}

export function getCoachCertificationOverview() {
    return request({
        url: '/api/coach-certifications/overview',
        method: 'get'
    })
}

export function addCoachCertification(data) {
    return request({
        url: '/api/coach-certifications',
        method: 'post',
        data
    })
}

export function updateCoachCertification(certificationId, data) {
    return request({
        url: `/api/coach-certifications/${certificationId}`,
        method: 'put',
        data
    })
}

export function reviewCoachCertification(certificationId, data) {
    return request({
        url: `/api/coach-certifications/${certificationId}/review`,
        method: 'put',
        data
    })
}

export function deleteCoachCertification(certificationId) {
    return request({
        url: `/api/coach-certifications/${certificationId}`,
        method: 'delete'
    })
}
