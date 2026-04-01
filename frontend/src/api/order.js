import request from '@/utils/request'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/api/orders',
    method: 'post',
    data
  })
}

// 查询订单详情
export function getOrderDetail(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'get'
  })
}

// 查询订单列表
export function getOrders(type = 'my') {
  return request({
    url: '/api/orders',
    method: 'get',
    params: { type }
  })
}

// 接单
export function acceptOrder(id) {
  return request({
    url: `/api/orders/${id}/accept`,
    method: 'put'
  })
}

// 上传服务凭证
export function uploadProof(id, proofImages) {
  return request({
    url: `/api/orders/${id}/proof`,
    method: 'put',
    data: { proofImages }
  })
}

// 确认完成
export function completeOrder(id) {
  return request({
    url: `/api/orders/${id}/complete`,
    method: 'put'
  })
}

// 取消订单
export function cancelOrder(id) {
  return request({
    url: `/api/orders/${id}`,
    method: 'delete'
  })
}
