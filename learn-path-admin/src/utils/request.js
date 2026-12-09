import axios from 'axios'
import { Message } from 'element-ui'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = token
  }
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 0) {
      return res
    }
    if (res.code === 401) {
      localStorage.removeItem('token')
      router.push('/login').catch(() => {})
      Message.error(res.msg || '请先登录')
      return Promise.reject(res)
    }
    Message.error(res.msg || '操作失败')
    return Promise.reject(res)
  },
  error => {
    Message.error('系统繁忙，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
