import request from '@/config/axios'

/**
 * 获取 Redis 监控信息。
 *
 * @returns 请求成功后返回redis 监控信息
 * @since 1.0.0
 */
export const getCache = () => {
  return request.get({ url: '/infra/redis/get-monitor-info' })
}
