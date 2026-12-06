import { BASE_URL, API_PREFIX } from './config'

function token() {
  return uni.getStorageSync('pet_token') || ''
}

/**
 * 去掉 undefined / null / 空字符串参数。
 * 小程序 uni.request 会把 undefined 序列化成字符串 "undefined"，
 * 导致后端 Long 类型参数转换失败。
 */
function cleanParams(data) {
  if (!data || typeof data !== 'object' || Array.isArray(data)) return data
  const result = {}
  Object.keys(data).forEach((key) => {
    const value = data[key]
    if (value !== undefined && value !== null && value !== '') {
      result[key] = value
    }
  })
  return result
}

export function request(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + API_PREFIX + options.url,
      method: options.method || 'GET',
      data: cleanParams(options.data || {}),
      header: {
        'Content-Type': 'application/json',
        ...(token() ? { Authorization: 'Bearer ' + token() } : {}),
        ...(options.header || {})
      },
      success(res) {
        const body = res.data
        if (res.statusCode === 401) {
          uni.removeStorageSync('pet_token')
          uni.removeStorageSync('pet_user')
          uni.showToast({ title: '请先登录', icon: 'none' })
          setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 400)
          reject(new Error('未登录'))
          return
        }
        if (body && typeof body.code === 'number' && body.code !== 0) {
          uni.showToast({ title: body.message || '请求失败', icon: 'none' })
          reject(new Error(body.message || '请求失败'))
          return
        }
        resolve(body ? body.data : null)
      },
      fail(err) {
        uni.showToast({ title: '网络异常，请检查后端服务', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const api = {
  home: () => request({ url: '/home' }),
  products: (data) => request({ url: '/product/list', data }),
  product: (id) => request({ url: `/product/${id}` }),
  reviews: (id) => request({ url: `/product/${id}/reviews` }),
  categories: () => request({ url: '/category/tree' }),
  login: (data) => request({ url: '/auth/login', method: 'POST', data }),
  register: (data) => request({ url: '/auth/register', method: 'POST', data }),
  me: () => request({ url: '/auth/me' }),

  cart: () => request({ url: '/cart/list' }),
  cartAdd: (data) => request({ url: '/cart/add', method: 'POST', data }),
  cartUpdate: (id, data) => request({ url: `/cart/${id}`, method: 'PUT', data }),
  cartRemove: (id) => request({ url: `/cart/${id}`, method: 'DELETE' }),
  cartCount: () => request({ url: '/cart/count' }),

  addresses: () => request({ url: '/address/list' }),
  createAddress: (data) => request({ url: '/address', method: 'POST', data }),
  coupons: () => request({ url: '/coupon/mine' }),
  submitOrder: (data) => request({ url: '/order/submit', method: 'POST', data }),
  orders: (data) => request({ url: '/order/list', data }),
  order: (id) => request({ url: `/order/${id}` }),
  pay: (id, data) => request({ url: `/order/${id}/pay`, method: 'POST', data }),
  cancelOrder: (id) => request({ url: `/order/${id}/cancel`, method: 'PUT' }),
  confirmOrder: (id) => request({ url: `/order/${id}/confirm`, method: 'PUT' }),
  logistics: (id) => request({ url: `/order/${id}/logistics` }),

  services: (data) => request({ url: '/service/list', data }),
  service: (id) => request({ url: `/service/${id}` }),
  slots: (id, data) => request({ url: `/service/${id}/slots`, data }),
  stores: () => request({ url: '/store/list' }),
  staff: (id) => request({ url: `/store/${id}/staff` }),
  appointments: () => request({ url: '/appointment/list' }),
  createAppointment: (data) => request({ url: '/appointment', method: 'POST', data }),
  cancelAppointment: (id) => request({ url: `/appointment/${id}/cancel`, method: 'PUT' }),

  aiChat: (data) => request({ url: '/ai/chat', method: 'POST', data }),
  aiSuggestions: () => request({ url: '/ai/suggestions' }),
  aiRecommend: (limit = 6) => request({ url: '/ai/recommend', data: { limit } })
}

export function isLoggedIn() {
  return !!token()
}
