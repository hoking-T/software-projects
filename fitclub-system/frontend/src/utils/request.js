import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

/** 对应《系统实现及部署报告》代码 4-12：统一解包 Result.data、401 跳转、错误码中文映射 */
export const ERROR_MESSAGES = {
  AUTH_FAILED: '用户名或密码错误',
  UNAUTHORIZED: '未登录或令牌已过期，请重新登录',
  FORBIDDEN: '无权限访问该资源',
  VALIDATION_ERROR: '参数校验失败，请检查输入',
  USERNAME_EXISTS: '用户名已存在',
  PHONE_EXISTS: '手机号已存在',
  RESOURCE_IN_USE: '资源已被引用，禁止删除',
  ORDER_NOT_FOUND: '缴费订单不存在',
  ORDER_STATUS_INVALID: '订单状态不允许该操作',
  PAY_GATEWAY_ERROR: '模拟支付网关处理失败，请稍后重试',
  CARD_INVALID: '会员卡无效或已过期，请先缴费续卡',
  BOOKING_CONFLICT: '该时段已被预约，请选择其他时段',
  BOOKING_FULL: '该时段预约人数已满，请选择其他时段',
  CANCEL_NOT_ALLOWED: '预约开始不足 2 小时或状态不允许取消',
  INVALID_BOOKING_STATUS: '预约状态不允许打卡',
  CHECKIN_WINDOW_CLOSED: '当前不在打卡时间内（开始前 30 分钟至结束后 30 分钟）',
  EQUIPMENT_UNAVAILABLE: '所选器械当前不可用，请更换器械或稍后再试',
  INTERNAL_ERROR: '系统内部错误，请联系管理员'
}

const service = axios.create({ baseURL: '/api', timeout: 10000 })

service.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) config.headers.Authorization = `Bearer ${auth.token}`
  return config
})

service.interceptors.response.use(
  (res) => res.data.data,
  (err) => {
    const { status, data } = err.response || {}
    if (status === 401) {
      useAuthStore().logout()
      router.replace({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    }
    const text = ERROR_MESSAGES[data?.code] || data?.message || '网络异常，请稍后重试'
    ElMessage.error(text)
    return Promise.reject(err)
  }
)

export default service
