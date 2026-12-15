import type { RawAxiosRequestHeaders } from 'axios'
export {}
declare global {
  /**
   * 历史编号可为安全整数，雪花 ID 按字符串原样传递。
   *
   * @since 1.0.0
   */
  type EntityId = number | string

  /**
   * 支持传入参数和返回值的函数类型。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  interface Fn<T = any> {
    (...arg: T[]): T
  }

  /**
   * 允许取空值的数据类型。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  type Nullable<T> = T | null

  /**
   * 页面元素的响应式引用。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  type ElRef<T extends HTMLElement = HTMLDivElement> = Nullable<T>

  /**
   * 按键访问的数据映射。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @typeParam K - 属性键类型
   * @since 1.0.0
   */
  type Recordable<T = any, K = string> = Record<K extends null | undefined ? string : K, T>

  /**
   * 组件实例的引用类型。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  type ComponentRef<T extends abstract new (...args: any) => any> = InstanceType<T>

  /**
   * 支持的语言由 src/config/locale.ts 语言注册表推导。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  type LocaleType = import('@/config/locale').LocaleCode

  /**
   * 延迟任务的定时器句柄。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  declare type TimeoutHandle = ReturnType<typeof setTimeout>
  /**
   * 周期任务的定时器句柄。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  declare type IntervalHandle = ReturnType<typeof setInterval>

  const _hmt: any[]

  /**
   * 浏览器全局对象的扩展属性。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface Window {
    /**
     * 页面统计事件队列。
     *
     * @since 1.0.0
     */
    _hmt?: any[]
    /**
     * BPMN实例。
     *
     * @since 1.0.0
     */
    bpmnInstances?: any
  }

  /**
   * 计算表格汇总行所需的列和行数据。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  type SummaryMethodProps<T extends Recordable = Recordable> = Parameters<
    import('element-plus').SummaryMethod<T>
  >[0]

  /**
   * HTTP请求头。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  type AxiosHeaders =
    'application/json' | 'application/x-www-form-urlencoded' | 'multipart/form-data'

  /**
   * 客户端支持的HTTP方法。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  type AxiosMethod = 'get' | 'post' | 'delete' | 'put' | 'GET' | 'POST' | 'DELETE' | 'PUT'

  /**
   * 客户端支持的响应体类型。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  type AxiosResponseType = 'arraybuffer' | 'blob' | 'document' | 'json' | 'text' | 'stream'

  /**
   * HTTP客户端的请求配置。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface AxiosConfig {
    /**
     * 请求参数。
     *
     * @since 1.0.0
     */
    params?: any
    /**
     * 当前数据项。
     *
     * @since 1.0.0
     */
    data?: any
    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    url?: string
    /**
     * 目标方法。
     *
     * @since 1.0.0
     */
    method?: AxiosMethod
    /**
     * 请求头集合。
     *
     * @since 1.0.0
     */
    headers?: RawAxiosRequestHeaders
    /**
     * 请求头类型。
     *
     * @since 1.0.0
     */
    headersType?: string
    /**
     * 响应类型。
     *
     * @since 1.0.0
     */
    responseType?: AxiosResponseType
  }

  /**
   * 后端统一响应的状态和数据。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  interface IResponse<T = any> {
    /**
     * 编码。
     *
     * @since 1.0.0
     */
    code: string
    /**
     * 当前数据项。
     *
     * @since 1.0.0
     */
    data: T extends any ? T : T & any
  }

  /**
   * 列表查询的分页参数。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface PageParam {
    /**
     * 每页显示的记录数。
     *
     * @since 1.0.0
     */
    pageSize?: number
    /**
     * 当前页码，从第1页开始。
     *
     * @since 1.0.0
     */
    pageNo?: number
  }

  /**
   * 带有父子关系的树节点。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface Tree {
    /**
     * 记录编号。
     *
     * @since 1.0.0
     */
    id: number
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    name: string
    /**
     * 下级节点列表。
     *
     * @since 1.0.0
     */
    children?: Tree[] | any[]
  }
  /**
   * 分页数据公共返回。
   *
   * @author HuWillis
   * @typeParam T - 输入数据的类型
   * @since 1.0.0
   */
  interface PageResult<T> {
    /**
     * 数据。
     *
     * @since 1.0.0
     */
    list: T
    /**
     * 总量。
     *
     * @since 1.0.0
     */
    total: number
  }
}
