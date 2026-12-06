import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const merchantHttp = axios.create({
  baseURL: '/api/merchant/v1',
  timeout: 20000
})

merchantHttp.interceptors.request.use((config) => {
  const token = localStorage.getItem('merchant_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

merchantHttp.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      ElMessage.error(body.message || '操作失败')
      return Promise.reject(new Error(body.message || '操作失败'))
    }
    return body?.data
  },
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      localStorage.removeItem('merchant_token')
      localStorage.removeItem('merchant_name')
      ElMessage.warning('商家登录已失效或无门店权限，请重新登录')
      router.replace('/login')
    } else {
      ElMessage.error(error.response?.data?.message || '网络异常，请稍后再试')
    }
    return Promise.reject(error)
  }
)

export const merchantApi = {
  login: async (data: { username: string; password: string }) => {
    const response = await axios.post('/api/v1/auth/merchant/login', data)
    const body = response.data
    if (!body || body.code !== 0) {
      throw new Error(body?.message || '商家登录失败')
    }
    return body.data
  },
  dashboard: () => merchantHttp.get<any>('/dashboard'),
  products: (params: any) => merchantHttp.get<any>('/product/list', { params }),
  product: (id: number) => merchantHttp.get<any>(`/product/${id}`),
  createProduct: (data: any) => merchantHttp.post<any>('/product', data),
  updateProduct: (id: number, data: any) => merchantHttp.put<any>(`/product/${id}`, data),
  deleteProduct: (id: number) => merchantHttp.delete<any>(`/product/${id}`),
  productStatus: (id: number, status: number) =>
    merchantHttp.put<any>(`/product/${id}/status`, null, { params: { status } }),
  orders: (params: any) => merchantHttp.get<any>('/order/list', { params }),
  order: (id: number) => merchantHttp.get<any>(`/order/${id}`),
  shipOrder: (id: number, data: any) => merchantHttp.put<any>(`/order/${id}/ship`, data),
  appointments: (params?: any) => merchantHttp.get<any>('/appointment/list', { params }),
  appointmentStatus: (id: number, status: number) =>
    merchantHttp.put<any>(`/appointment/${id}/status`, null, { params: { status } }),
  categories: async () => (await axios.get('/api/v1/category/tree')).data.data
}
