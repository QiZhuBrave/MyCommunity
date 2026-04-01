import request from '@/utils/request'

export function register(email, password, nickname) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data: { email, password, nickname }
  })
}

export function login(email, password) {
  return request({
    url: '/api/auth/sessions',
    method: 'post',
    data: { email, password }
  })
}

export function logout() {
  return request({
    url: '/auth/sessions',
    method: 'delete'
  })
}
