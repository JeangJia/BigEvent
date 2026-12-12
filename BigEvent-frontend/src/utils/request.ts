import { ElMessage } from 'element-plus'
import axios from 'axios'

import router from '@/router'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
const instance = axios.create({ baseURL, timeout: 10000 })

// 请求拦截器：统一注入 token（必须原样返回 config）
instance.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')
        if (token) {
            // 后端拦截器读取的是 token 头（LoginInterceptor.TOKEN_HEADER）
            config.headers.token = token
        }
        return config
    },
    (error) => Promise.reject(error),
)

// 响应拦截器：统一处理业务错误和登录失效
instance.interceptors.response.use(
    (response) => {
        const body = response.data
        // 后端约定：HTTP 200 + code !== 0 表示业务失败
        if (typeof body?.code === 'number' && body.code !== 0) {
            ElMessage.error(body.msg || '请求失败')
            return Promise.reject(new Error(body.msg || '请求失败'))
        }
        return response
    },
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token')
            ElMessage.error('登录已失效，请重新登录')
            // 已经在登录页就不再重复跳转
            if (router.currentRoute.value.path !== '/login') {
                router.push({
                    path: '/login',
                    query: { redirect: router.currentRoute.value.fullPath },
                })
            }
        } else {
            ElMessage.error(error.response?.data?.msg || '网络异常，请稍后再试')
        }
        return Promise.reject(error)
    },
)

export default instance
