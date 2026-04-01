import request from '@/utils/request'

export const adminLogin = (data) => {
  return request({
    url: '/api/admin/sessions',
    method: 'POST',
    data
  })
}

export const getUsers = (params) => {
  return request({
    url: '/api/admin/users',
    method: 'GET',
    params
  })
}

export const updateUserStatus = (userId, status) => {
  return request({
    url: `/api/admin/users/${userId}/status`,
    method: 'PUT',
    data: { status }
  })
}

export const getOrders = (params) => {
  return request({
    url: '/api/admin/orders',
    method: 'GET',
    params
  })
}

export const getCertifications = (params) => {
  return request({
    url: '/api/admin/certifications',
    method: 'GET',
    params
  })
}
