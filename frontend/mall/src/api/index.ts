import http from './http'

export const api = {
  home: () => http.get<any>('/home'),
  products: (params: any) => http.get<any>('/product/list', { params }),
  search: (params: any) => http.get<any>('/product/search', { params }),
  product: (id: number | string) => http.get<any>(`/product/${id}`),
  productReviews: (id: number | string) => http.get<any>(`/product/${id}/reviews`),
  categories: () => http.get<any>('/category/tree'),
  brands: () => http.get<any>('/brand/list'),

  login: (data: any) => http.post<any>('/auth/login', data),
  register: (data: any) => http.post<any>('/auth/register', data),
  me: () => http.get<any>('/auth/me'),

  cartList: () => http.get<any>('/cart/list'),
  cartCount: () => http.get<any>('/cart/count'),
  cartAdd: (data: any) => http.post<any>('/cart/add', data),
  cartUpdate: (id: number, data: any) => http.put<any>(`/cart/${id}`, data),
  cartRemove: (id: number) => http.delete<any>(`/cart/${id}`),
  cartCheckAll: (checked: boolean) => http.put<any>('/cart/check-all', null, { params: { checked } }),

  addresses: () => http.get<any>('/address/list'),
  createAddress: (data: any) => http.post<any>('/address', data),
  updateAddress: (id: number, data: any) => http.put<any>(`/address/${id}`, data),
  deleteAddress: (id: number) => http.delete<any>(`/address/${id}`),

  submitOrder: (data: any) => http.post<any>('/order/submit', data),
  orders: (params: any) => http.get<any>('/order/list', { params }),
  order: (id: number | string) => http.get<any>(`/order/${id}`),
  payOrder: (id: number | string, data: any) => http.post<any>(`/order/${id}/pay`, data),
  cancelOrder: (id: number | string) => http.put<any>(`/order/${id}/cancel`),
  confirmOrder: (id: number | string) => http.put<any>(`/order/${id}/confirm`),
  logistics: (id: number | string) => http.get<any>(`/order/${id}/logistics`),
  reviewOrder: (id: number | string, data: any) => http.post<any>(`/order/${id}/review`, data),
  orderLogs: (id: number | string) => http.get<any>(`/order/${id}/logs`),

  services: (params?: any) => http.get<any>('/service/list', { params }),
  service: (id: number | string) => http.get<any>(`/service/${id}`),
  slots: (id: number | string, params: any) => http.get<any>(`/service/${id}/slots`, { params }),
  stores: () => http.get<any>('/store/list'),
  staff: (storeId: number | string) => http.get<any>(`/store/${storeId}/staff`),
  createAppointment: (data: any) => http.post<any>('/appointment', data),
  appointments: () => http.get<any>('/appointment/list'),
  cancelAppointment: (id: number) => http.put<any>(`/appointment/${id}/cancel`),

  coupons: () => http.get<any>('/coupon/available'),
  myCoupons: () => http.get<any>('/coupon/mine'),
  claimCoupon: (id: number) => http.post<any>(`/coupon/${id}/claim`),

  aiChat: (data: any) => http.post<any>('/ai/chat', data),
  aiSuggestions: () => http.get<any>('/ai/suggestions'),
  aiRecommend: (limit = 6) => http.get<any>('/ai/recommend', { params: { limit } }),

  updateProfile: (data: any) => http.put<any>('/user/profile', data),
  points: () => http.get<any>('/user/points'),
  memberLevels: () => http.get<any>('/user/member-levels')
}
