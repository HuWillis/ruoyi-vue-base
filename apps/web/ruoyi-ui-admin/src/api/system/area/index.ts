import request from '@/config/axios'

/**
 * 获得地区树。
 *
 * @returns 请求成功后返回地区树
 * @since 1.0.0
 */
export const getAreaTree = async () => {
  return await request.get({ url: '/system/area/tree' })
}

/**
 * 获得 IP 对应的地区名。
 *
 * @param ip - IP地址
 * @returns 请求成功后返回 IP 对应的地区名
 * @since 1.0.0
 */
export const getAreaByIp = async (ip: string) => {
  return await request.get({ url: '/system/area/get-by-ip?ip=' + ip })
}
