import request from '@/config/axios'

/**
 * SSE配置数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SseConfigVO {
  /**
   * SSE 是否开启。
   *
   * @since 1.0.0
   */
  sseEnabled: boolean
  /**
   * SSE 接口路径前缀。
   *
   * @since 1.0.0
   */
  ssePath?: string
  /**
   * SSE 心跳间隔，单位：毫秒。
   *
   * @since 1.0.0
   */
  sseHeartbeatInterval?: number
  /**
   * SSE 重连间隔，单位：毫秒。
   *
   * @since 1.0.0
   */
  sseRetryInterval?: number
  /**
   * WebSocket 是否开启。
   *
   * @since 1.0.0
   */
  websocketEnabled: boolean
}

/**
 * 管理端SSE 演示消息发送。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SseDemoSendReqVO {
  /**
   * 接收人编号，为空时发送给所有管理员。
   *
   * @since 1.0.0
   */
  toUserId?: EntityId
  /**
   * 消息内容。
   *
   * @since 1.0.0
   */
  text: string
}

/**
 * 获得 SSE 配置。
 *
 * @returns 请求成功后返回 SSE 配置
 * @since 1.0.0
 */
export const getSseConfig = async () => {
  return await request.get<SseConfigVO>({ url: '/infra/sse/get-config' })
}

/**
 * 发送 SSE 演示消息，返回事件编号。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const sendSseDemo = async (data: SseDemoSendReqVO) => {
  return await request.post<string>({ url: '/infra/sse/send-demo', data })
}

/**
 * 关闭 SSE 连接。SSE 接口与 WebSocket 一样不带 /admin-api 前缀，所以 baseURL 使用 VITE_BASE_URL。
 *
 * @param connectionId - 连接编号
 * @param ssePath - SSE路径
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const closeSseConnection = async (connectionId: string, ssePath = '/infra/sse') => {
  return await request.post<boolean>({
    baseURL: import.meta.env.VITE_BASE_URL,
    url: `${ssePath}/close`,
    params: { connectionId }
  })
}
