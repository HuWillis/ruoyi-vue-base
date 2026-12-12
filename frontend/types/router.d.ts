import type { RouteRecordRaw } from 'vue-router'
import { defineComponent } from 'vue'

/**
 * redirect: noredirect        当设置 noredirect 的时候该路由在面包屑导航中不可被点击。
 * name:'router-name'          设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * meta : {
 *     hidden: true              当设置 true 的时候该路由不会再侧边栏出现 如404，login等页面(默认 false)
 *     alwaysShow: true          当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式，
 *                               只有一个时，会将那个子路由当做根路由显示在侧边栏，
 *                               若你想不管路由下面的 children 声明的个数都显示你的根路由，
 *                               你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，
 *                               一直显示根路由(默认 false)
 *     title: 'title'            设置该路由在侧边栏和面包屑中展示的名字
 *     titleSuffix: '2'          当 path 和 title 重复时的后缀或备注
 *     icon: 'svg-name'          设置该路由的图标
 *     noCache: true             如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
 *     viewKey: 'view-name'      设置稳定的页面实例标识，路由地址变化时复用同一个组件实例
 *     breadcrumb: false         如果设置为false，则不会在breadcrumb面包屑中显示(默认 true)
 *     affix: true               如果设置为true，则会一直固定在标签页内容中(默认 false)
 *     noTagsView: true          如果设置为true，则不会出现在tag中(默认 false)
 *     activeMenu: '/home'  显示高亮的路由路径
 *     followAuth: '/home'  跟随哪个路由进行权限过滤
 *     canTo: true               设置为true即使hidden为true，也依然可以进行路由跳转(默认 false)
 *   }
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface RouteMetaCustom extends Record<string | number | symbol, unknown> {
  /**
   * 是否在菜单中隐藏。
   *
   * @since 1.0.0
   */
  hidden?: boolean
  /**
   * 是否始终显示父级菜单。
   *
   * @since 1.0.0
   */
  alwaysShow?: boolean
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title?: string
  /**
   * 标题后缀。
   *
   * @since 1.0.0
   */
  titleSuffix?: string
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon?: string
  /**
   * 是否跳过页面缓存。
   *
   * @since 1.0.0
   */
  noCache?: boolean
  /**
   * 视图实例的缓存标识。
   *
   * @since 1.0.0
   */
  viewKey?: string
  /**
   * 面包屑导航。
   *
   * @since 1.0.0
   */
  breadcrumb?: boolean
  /**
   * 是否启用 affix。
   *
   * @since 1.0.0
   */
  affix?: boolean
  /**
   * 活跃菜单。
   *
   * @since 1.0.0
   */
  activeMenu?: string
  /**
   * 是否隐藏页面标签。
   *
   * @since 1.0.0
   */
  noTagsView?: boolean
  /**
   * 关联的权限校验路径。
   *
   * @since 1.0.0
   */
  followAuth?: string
  /**
   * 是否启用 canTo。
   *
   * @since 1.0.0
   */
  canTo?: boolean
  /**
   * 地址中的锚点。
   *
   * @since 1.0.0
   */
  hash?: string
  /**
   * 内嵌页面地址。
   *
   * @since 1.0.0
   */
  iframeSrc?: string
  /**
   * 跳转地址。
   *
   * @since 1.0.0
   */
  link?: string
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params?: Recordable
  /**
   * 查询参数。
   *
   * @since 1.0.0
   */
  query?: Recordable
}

declare module 'vue-router' {
  /**
   * 路由的菜单展示、缓存和访问控制选项。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface RouteMeta extends RouteMetaCustom {}
}

/**
 * 路由渲染使用的组件类型。
 *
 * @author HuWillis
 * @typeParam T - 输入数据的类型
 * @since 1.0.0
 */
type Component<T = any> =
  ReturnType<typeof defineComponent> | (() => Promise<typeof import('*.vue')>) | (() => Promise<T>)

// RouteRecordRaw 为联合类型，Omit 后 component/children 仍为 vue-router 的类型，
// 与下方自定义的 component（含 string）、children（自定义记录数组）不兼容，需一并排除
declare global {
  /**
   * 应用路由记录的结构。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface AppRouteRecordRaw extends Omit<RouteRecordRaw, 'meta' | 'component' | 'children'> {
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    name: string
    /**
     * 路由附加信息。
     *
     * @since 1.0.0
     */
    meta: RouteMetaCustom
    /**
     * 渲染使用的组件。
     *
     * @since 1.0.0
     */
    component?: Component | string
    /**
     * 下级节点列表。
     *
     * @since 1.0.0
     */
    children?: AppRouteRecordRaw[]
    /**
     * 组件接收的属性。
     *
     * @since 1.0.0
     */
    props?: Recordable
    /**
     * 包含查询参数的完整路由路径。
     *
     * @since 1.0.0
     */
    fullPath?: string
    /**
     * 切换页面时是否缓存组件实例。
     *
     * @since 1.0.0
     */
    keepAlive?: boolean
  }

  /**
   * 自定义路由的配置结构。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface AppCustomRouteRecordRaw extends Omit<
    RouteRecordRaw,
    'meta' | 'component' | 'children'
  > {
    /**
     * 图标标识。
     *
     * @since 1.0.0
     */
    icon: any
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    name: string
    /**
     * 路由附加信息。
     *
     * @since 1.0.0
     */
    meta: RouteMetaCustom
    /**
     * 渲染使用的组件。
     *
     * @since 1.0.0
     */
    component: string
    /**
     * 组件名称。
     *
     * @since 1.0.0
     */
    componentName?: string
    /**
     * 记录编号。
     *
     * @since 1.0.0
     */
    id?: number | string
    /**
     * 访问路径。
     *
     * @since 1.0.0
     */
    path: string
    /**
     * 重定向地址。
     *
     * @since 1.0.0
     */
    redirect?: string
    /**
     * 下级节点列表。
     *
     * @since 1.0.0
     */
    children?: AppCustomRouteRecordRaw[]
    /**
     * 切换页面时是否缓存组件实例。
     *
     * @since 1.0.0
     */
    keepAlive?: boolean
    /**
     * 是否可见。
     *
     * @since 1.0.0
     */
    visible?: boolean
    /**
     * 上级节点编号。
     *
     * @since 1.0.0
     */
    parentId?: number
    /**
     * 是否始终显示父级菜单。
     *
     * @since 1.0.0
     */
    alwaysShow?: boolean
  }
}
