/// <reference types="vite/client" />

declare module '*.vue' {
  import { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

/**
 * 构建时注入客户端的环境变量。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface ImportMetaEnv {
  /**
   * 浏览器标签和应用界面中的项目名称。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_TITLE: string
  /**
   * 本地开发服务监听端口。
   *
   * @since 1.0.0
   */
  readonly VITE_PORT: number
  /**
   * 开发服务启动后是否自动打开浏览器。
   *
   * @since 1.0.0
   */
  readonly VITE_OPEN: string
  /**
   * 开发模式开关。
   *
   * @since 1.0.0
   */
  readonly VITE_DEV: string
  /**
   * 登录时是否展示图形验证码。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_CAPTCHA_ENABLE: string
  /**
   * 是否启用租户选择。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_TENANT_ENABLE: string
  /**
   * 登录页预填的租户名称。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_DEFAULT_LOGIN_TENANT: string
  /**
   * 登录页预填的账号。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_DEFAULT_LOGIN_USERNAME: string
  /**
   * 开发环境的登录预填项，不能放置真实凭据。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_DEFAULT_LOGIN_PASSWORD: string
  /**
   * 是否展示页面文档提示。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_DOCALERT_ENABLE: string
  /**
   * 后端请求的基础地址。
   *
   * @since 1.0.0
   */
  readonly VITE_BASE_URL: string
  /**
   * 管理接口的请求路径前缀。
   *
   * @since 1.0.0
   */
  readonly VITE_API_URL: string
  /**
   * 前端部署的资源基础路径。
   *
   * @since 1.0.0
   */
  readonly VITE_BASE_PATH: string
  /**
   * 构建时是否移除调试断点。
   *
   * @since 1.0.0
   */
  readonly VITE_DROP_DEBUGGER: string
  /**
   * 构建时是否清除控制台输出。
   *
   * @since 1.0.0
   */
  readonly VITE_DROP_CONSOLE: string
  /**
   * 构建时是否输出源码映射。
   *
   * @since 1.0.0
   */
  readonly VITE_SOURCEMAP: string
  /**
   * 打包产物输出目录。
   *
   * @since 1.0.0
   */
  readonly VITE_OUT_DIR: string
  /**
   * 是否生成构建产物分析报告。
   *
   * @since 1.0.0
   */
  readonly VITE_USE_BUNDLE_ANALYZER?: string
  /**
   * CSS 分包开关，仅为 'false' 时合并为单个 CSS 文件，缺省时按 chunk 拆分。
   *
   * @since 1.0.0
   */
  readonly VITE_USE_CSS_SPLIT?: string
  /**
   * 是否使用在线图标，缺省时在线（按需请求 Iconify API）；仅为 'false' 时构建离线图标子集。
   *
   * @since 1.0.0
   */
  readonly VITE_USE_ONLINE_ICON?: string
  /**
   * 离线图标额外名称，逗号分隔的 prefix:name（如 mdi:home,tabler:ai），用于后台菜单等源码中没有字面量的图标。
   *
   * @since 1.0.0
   */
  readonly VITE_OFFLINE_ICONS?: string
  /**
   * Element Plus 全量样式，仅为 'true' 时一次性引入全量样式并关闭按需样式，缺省按需引入。
   *
   * @since 1.0.0
   */
  readonly VITE_USE_ALL_ELEMENT_PLUS_STYLE?: string
  /**
   * CSS 产物目标，逗号分隔（如 chrome87,safari14），仅影响 CSS 转换/压缩；缺省使用 Vite 默认目标。
   *
   * @since 1.0.0
   */
  readonly VITE_CSS_TARGET?: string
  /**
   * dev 启动后复制服务地址到剪贴板，取值 local / network，缺省不复制。
   *
   * @since 1.0.0
   */
  readonly VITE_DEV_URL_COPY?: string
  /**
   * 可视化界面的访问地址。
   *
   * @since 1.0.0
   */
  readonly VITE_GOVIEW_URL: string
  /**
   * 是否隐藏全局设置（顶部齿轮及设置抽屉），仅为 'true' 时隐藏，缺省时显示。
   *
   * @since 1.0.0
   */
  readonly VITE_HIDE_GLOBAL_SETTING?: string
  /**
   * 文件预览 File Viewer 完整版静态资源目录（@file-viewer/web-full@3.3.3 的 dist 目录），缺省使用 jsDelivr 固定版本。
   *
   * @since 1.0.0
   */
  readonly VITE_FILE_VIEWER_ASSET_BASE_URL?: string
  /**
   * API 加解密相关配置。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_API_ENCRYPT_ENABLE: string
  /**
   * 用于标识加密请求的请求头名称。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_API_ENCRYPT_HEADER: string
  /**
   * 与后端约定的接口加密算法。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_API_ENCRYPT_ALGORITHM: string
  /**
   * 请求加密配置，前端构建产物对用户可见。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_API_ENCRYPT_REQUEST_KEY: string
  /**
   * 响应解密配置，前端构建产物对用户可见。
   *
   * @since 1.0.0
   */
  readonly VITE_APP_API_ENCRYPT_RESPONSE_KEY: string
  /**
   * AJ 报表 Excel 设计器、查看器的 Luckysheet 资源地址（CDN 或静态服务器，部署必填，没有默认值）
   *
   * @since 1.0.0
   */
  readonly VITE_AJREPORT_LUCKYSHEET_BASE_URL?: string
}

// 离线图标子集（build/vite/offlineIcons.ts 生成）
declare module 'virtual:offline-icons' {
  import type { IconifyJSON } from '@iconify/vue'
  // 是否为离线图标模式（VITE_USE_ONLINE_ICON=false）
  export const offline: boolean
  // 离线模式下需注册的图标子集；在线模式为空数组
  export const collections: IconifyJSON[]
}

declare module 'virtual:offline-icons/deferred' {
  export { collections } from 'virtual:offline-icons'
}

// Element Plus 全量样式（build/vite/elementPlusStyle.ts 生成），仅作副作用导入
declare module 'virtual:element-plus-style' {}

declare global {
  /**
   * 前端模块可读取的构建信息。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface ImportMeta {
    /**
     * 构建环境参数。
     *
     * @since 1.0.0
     */
    readonly env: ImportMetaEnv
  }
}
