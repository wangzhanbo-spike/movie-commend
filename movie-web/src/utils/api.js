import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 15000,
})

// 请求拦截器：自动附加 Token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理错误
api.interceptors.response.use(
  response => {
    const body = response.data
    // 后端返回 HTTP 200 但业务 code 非 200 时，当作错误处理
    if (body && body.code !== undefined && body.code !== 200) {
      const msg = body.msg || '操作失败'
      return Promise.reject(new Error(msg))
    }
    return body
  },
  error => {
    const msg = error.response?.data?.msg || '网络请求失败'
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.dispatchEvent(new CustomEvent('show-login'))
    }
    return Promise.reject(new Error(msg))
  }
)

export default api
