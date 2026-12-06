import { BASE_URL, API_PREFIX } from './config'

function merchantToken() {
  return uni.getStorageSync('pet_admin_token') || ''
}

function withParams(url, params) {
  if (!params) return url
  const entries = Object.entries(params).filter(([, value]) =>
    value !== undefined && value !== null && value !== ''
  )
  if (!entries.length) return url
  const query = entries
    .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
    .join('&')
  return `${url}${url.includes('?') ? '&' : '?'}${query}`
}

export function merchantRequest(options) {
  return new Promise((resolve, reject) => {
    const url = withParams(options.url, options.params)
    const apiBase = options.management
      ? `${BASE_URL}/api`
      : `${BASE_URL}${API_PREFIX}`
    uni.request({
      url: apiBase + url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(merchantToken() && !options.noAuth
          ? { Authorization: `Bearer ${merchantToken()}` }
          : {})
      },
      success(response) {
        const body = response.data
        if (response.statusCode === 401) {
          uni.removeStorageSync('pet_admin_token')
          uni.removeStorageSync('pet_admin_name')
          uni.showToast({ title: '管理员登录已失效', icon: 'none' })
          if (!options.noAuth) {
            setTimeout(() => {
              uni.redirectTo({ url: '/pages/merchant/login' })
            }, 300)
          }
          reject(new Error('管理员登录已失效'))
          return
        }
        if (response.statusCode === 403 && !options.noAuth) {
          uni.removeStorageSync('pet_admin_token')
          uni.removeStorageSync('pet_admin_name')
          uni.showToast({ title: '该账号没有商家门店权限，请重新登录', icon: 'none' })
          setTimeout(() => {
            uni.redirectTo({ url: '/pages/merchant/login' })
          }, 300)
          reject(new Error('无商家门店权限'))
          return
        }
        if (body && typeof body.code === 'number' && body.code !== 0) {
          uni.showToast({ title: body.message || '操作失败', icon: 'none' })
          reject(new Error(body.message || '操作失败'))
          return
        }
        resolve(body ? body.data : null)
      },
      fail(error) {
        uni.showToast({ title: '网络异常，请检查后端服务', icon: 'none' })
        reject(error)
      }
    })
  })
}

export const merchantApi = {
  login: (data) => merchantRequest({
    url: '/auth/merchant/login',
    method: 'POST',
    data,
    noAuth: true
  }),
  dashboard: () => merchantRequest({ url: '/merchant/v1/dashboard', management: true }),
  products: (params) => merchantRequest({ url: '/merchant/v1/product/list', params, management: true }),
  productStatus: (id, status) => merchantRequest({
    url: `/merchant/v1/product/${id}/status`,
    method: 'PUT',
    params: { status },
    management: true
  }),
  orders: (params) => merchantRequest({ url: '/merchant/v1/order/list', params, management: true }),
  order: (id) => merchantRequest({ url: `/merchant/v1/order/${id}`, management: true }),
  shipOrder: (id, data) => merchantRequest({
    url: `/merchant/v1/order/${id}/ship`,
    method: 'PUT',
    data,
    management: true
  }),
  appointments: (params) => merchantRequest({ url: '/merchant/v1/appointment/list', params, management: true }),
  appointmentStatus: (id, status) => merchantRequest({
    url: `/merchant/v1/appointment/${id}/status`,
    method: 'PUT',
    params: { status },
    management: true
  })
}
