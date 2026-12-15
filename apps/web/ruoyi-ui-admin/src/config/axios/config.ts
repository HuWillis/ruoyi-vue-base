const config: {
  /**
   * 基础地址。
   *
   * @since 1.0.0
   */
  base_url: string
  /**
   * 结果编码。
   *
   * @since 1.0.0
   */
  result_code: number | string
  /**
   * 默认请求头。
   *
   * @since 1.0.0
   */
  default_headers: AxiosHeaders
  /**
   * 请求超时。
   *
   * @since 1.0.0
   */
  request_timeout: number
} = {
  /**
   * api请求基础路径
   */
  base_url: import.meta.env.VITE_BASE_URL + import.meta.env.VITE_API_URL,
  /**
   * 接口成功返回状态码
   */
  result_code: 200,

  /**
   * 接口请求超时时间
   */
  request_timeout: 30000,

  /**
   * 默认接口请求类型
   * 可选值：application/x-www-form-urlencoded multipart/form-data
   */
  default_headers: 'application/json'
}

export { config }
