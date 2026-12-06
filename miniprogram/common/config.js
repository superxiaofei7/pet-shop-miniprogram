// 小程序请求的服务端地址
// 当前本机 8080 被其他项目占用，后端运行在 8081；如改回 8080 请同步修改此处
// 真机调试时请改为局域网 IP 或已备案的 HTTPS 域名，并在微信公众平台配置合法域名
export const BASE_URL = 'http://localhost:8081'
export const API_PREFIX = '/api/v1'

export function asset(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return BASE_URL + path
}
