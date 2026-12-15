import request from '@/config/axios'

/**
 * 获得授权信息。
 *
 * @param clientId - 客户端标识
 * @returns 请求成功后返回授权信息
 * @since 1.0.0
 */
export const getAuthorize = (clientId: string) => {
  return request.get({ url: '/system/oauth2/authorize?clientId=' + clientId })
}

/**
 * 发起授权。
 *
 * @param responseType - 响应类型
 * @param clientId - 客户端标识
 * @param redirectUri - 授权后跳转地址
 * @param state - 当前状态
 * @param autoApprove - 自动审批
 * @param checkedScopes - 已选的授权范围
 * @param uncheckedScopes - 未勾选的授权范围
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const authorize = (
  responseType: string,
  clientId: string,
  redirectUri: string,
  state: string,
  autoApprove: boolean,
  checkedScopes: string[],
  uncheckedScopes: string[]
) => {
  // 构建 scopes
  const scopes = {}
  for (const scope of checkedScopes) {
    scopes[scope] = true
  }
  for (const scope of uncheckedScopes) {
    scopes[scope] = false
  }
  return request.post({
    url: '/system/oauth2/authorize',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    },
    params: {
      response_type: responseType,
      client_id: clientId,
      redirect_uri: redirectUri,
      state: state,
      auto_approve: autoApprove,
      scope: JSON.stringify(scopes)
    }
  })
}
