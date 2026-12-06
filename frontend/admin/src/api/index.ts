import axios from 'axios'
import http from './http'

export const api = {
  login: async (data: any) => {
    const response = await axios.post('/api/v1/auth/admin/login', data)
    const body = response.data
    if (!body || body.code !== 0) {
      throw new Error(body?.message || '登录失败')
    }
    return body.data
  },
  dashboard: () => http.get<any>('/dashboard'),
  categories: async () => (await axios.get('/api/v1/category/tree')).data.data,
  brands: async () => (await axios.get('/api/v1/brand/list')).data.data,
  stores: async () => (await axios.get('/api/v1/store/list')).data.data,

  products: (params: any) => http.get<any>('/product/list', { params }),
  product: (id: number) => http.get<any>(`/product/${id}`),
  createProduct: (data: any) => http.post<any>('/product', data),
  updateProduct: (id: number, data: any) => http.put<any>(`/product/${id}`, data),
  deleteProduct: (id: number) => http.delete<any>(`/product/${id}`),
  productStatus: (id: number, status: number) => http.put<any>(`/product/${id}/status`, null, { params: { status } }),

  orders: (params: any) => http.get<any>('/order/list', { params }),
  order: (id: number) => http.get<any>(`/order/${id}`),
  ship: (id: number, data: any) => http.put<any>(`/order/${id}/ship`, data),

  users: (params: any) => http.get<any>('/user/list', { params }),
  userStatus: (id: number, status: number) => http.put<any>(`/user/${id}/status`, null, { params: { status } }),
  merchants: () => http.get<any>('/merchants'),
  createMerchant: (data: any) => http.post<any>('/merchants', data),
  merchantStatus: (id: number, status: number) =>
    http.put<any>(`/merchants/${id}/status`, null, { params: { status } }),
  merchantStore: (id: number, storeId: number) =>
    http.put<any>(`/merchants/${id}/store`, null, { params: { storeId } }),

  appointments: (params?: any) => http.get<any>('/appointment/list', { params }),
  appointmentStatus: (id: number, status: number) =>
    http.put<any>(`/appointment/${id}/status`, null, { params: { status } }),

  coupons: () => http.get<any>('/marketing/coupons'),

  knowledge: (params?: any) => http.get<any>('/ai/knowledge', { params }),
  createKnowledge: (data: any) => http.post<any>('/ai/knowledge', data),
  updateKnowledge: (id: number, data: any) => http.put<any>(`/ai/knowledge/${id}`, data),
  deleteKnowledge: (id: number) => http.delete<any>(`/ai/knowledge/${id}`),
  aiLogs: (params: any) => http.get<any>('/ai/logs', { params }),
  aiCostStats: (params: any) => http.get<any>('/ai/cost-stats', { params }),
  prompts: () => http.get<any>('/ai/prompts'),
  updatePrompt: (id: number, data: any) => http.put<any>(`/ai/prompts/${id}`, data)
}
