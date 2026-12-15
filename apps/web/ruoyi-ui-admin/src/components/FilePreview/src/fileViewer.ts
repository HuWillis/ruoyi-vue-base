/**
 * Flyfish File Viewer 完整版（@file-viewer/web-full）按需加载器
 *
 * 职责划分：本文件只负责有副作用的引擎加载——注入 CDN/自托管入口脚本、超时与显式重试、模块级 Promise 缓存，
 * 以及与之配套的 viewer 公开 API 结构类型和错误类；文件类型解析、文件名、提示文案等纯工具放在 utils.ts。
 *
 * 1. 入口脚本只在首次真正预览时注入，模块级 Promise 去重，失败或超时后允许显式重试
 * 2. Word、PDF、Excel 等 renderer 由官方 lazy full preset 按文件类型从 `renderers/` 目录加载，这里不做预加载
 * 3. 仅声明本项目用到的公开 API 结构类型，依据 3.3.3 发布包的类型声明：
 *    @file-viewer/web-full dist/iife.d.ts、dist/global.d.ts；
 *    @file-viewer/core dist/browser/controller.d.ts、dist/contracts/types.d.ts
 */

/** 固定版本：升级时需要同步核对下方类型、默认地址与 SRI */
export const FILE_VIEWER_VERSION = '3.3.3'

/** 默认使用 jsDelivr 上固定版本的完整资源目录（入口脚本、renderers、vendor 均位于该目录） */
const DEFAULT_ASSET_BASE_URL = `https://cdn.jsdelivr.net/npm/@file-viewer/web-full@${FILE_VIEWER_VERSION}/dist/`

/** 完整版 IIFE 入口文件名 */
const ENTRY_SCRIPT_NAME = 'flyfish-file-viewer-web-full.iife.js'

/** 默认 CDN 入口脚本的 SRI，CDN 内容被篡改时浏览器拒绝执行；自托管目录由部署方负责，不做校验 */
const DEFAULT_ENTRY_INTEGRITY =
  'sha384-m4RvnJg4r+v+TQ/neanrIEYG8l7k0UvHaKZEWAqlRECUc1FeyuejpmO7aQhDYKxm'

/** 入口脚本加载超时时间（毫秒），入口约 2.29MB（gzip 约 683KB） */
const ENGINE_LOAD_TIMEOUT = 60_000

/**
 * viewer 内置操作，对应 FileViewerOperationType。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type FileViewerOperationType =
  'download' | 'print' | 'export-html' | 'zoom-in' | 'zoom-out' | 'zoom-reset'

/**
 * 操作前置钩子的上下文，对应 FileViewerOperationContext 中用到的字段。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerOperationContext {
  /**
   * 操作。
   *
   * @since 1.0.0
   */
  operation: FileViewerOperationType
  /**
   * 文件名。
   *
   * @since 1.0.0
   */
  filename: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: string
}

/**
 * 操作前置钩子，返回 false 时取消操作。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type FileViewerBeforeOperation = (
  context: FileViewerOperationContext
) => boolean | void | Promise<boolean | void>

/**
 * 工具栏配置，对应 FileViewerToolbarOptions 中用到的字段。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerToolbarOptions {
  /**
   * 下载。
   *
   * @since 1.0.0
   */
  download?: boolean
  /**
   * 打印。
   *
   * @since 1.0.0
   */
  print?: boolean
  /**
   * 导出页面的HTML内容。
   *
   * @since 1.0.0
   */
  exportHtml?: boolean
  /**
   * 是否启用 zoom。
   *
   * @since 1.0.0
   */
  zoom?: boolean
  /**
   * 查询条件。
   *
   * @since 1.0.0
   */
  search?: boolean
  /**
   * 主题。
   *
   * @since 1.0.0
   */
  theme?: boolean
  /**
   * 硬性开关：false 时同时拦截内置工具栏与 controller API 调用。
   *
   * @since 1.0.0
   */
  permissions?: Partial<Record<FileViewerOperationType, boolean>>
}

/**
 * viewer 配置，对应 FileViewerOptions 中用到的字段。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerOptions {
  /**
   * 主题。
   *
   * @since 1.0.0
   */
  theme?: 'light' | 'dark' | 'system'
  /**
   * 当前语言标识。
   *
   * @since 1.0.0
   */
  locale?: string
  /**
   * 工具栏。
   *
   * @since 1.0.0
   */
  toolbar?: boolean | FileViewerToolbarOptions
  /**
   * 压缩包内条目预览时的下载按钮。
   *
   * @since 1.0.0
   */
  archive?: {
    /**
     * 是否启用 entryActions。
     *
     * @since 1.0.0
     */
    entryActions?: {
      /**
       * 下载。
       *
       * @since 1.0.0
       */
      download?: boolean
    }
  }
  /**
   * CAD 渲染器自带的 PNG/JPEG 导出按钮。
   *
   * @since 1.0.0
   */
  cad?: {
    /**
     * 是否启用 showImageExport。
     *
     * @since 1.0.0
     */
    showImageExport?: boolean
  }
  /**
   * 全局操作前置钩子；viewer 会依次执行顶层与 toolbar 上的钩子，只在一处注册避免重复执行。
   *
   * @since 1.0.0
   */
  beforeOperation?: FileViewerBeforeOperation
}

/**
 * 挂载/加载参数，对应 ViewerMountOptions 中用到的字段；type 为扩展名而非 MIME。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerMountOptions {
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url?: string
  /**
   * 文件名。
   *
   * @since 1.0.0
   */
  filename?: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: string
  /**
   * 可选项列表。
   *
   * @since 1.0.0
   */
  options?: FileViewerOptions
}

/**
 * viewer 控制器，对应 ViewerController 中用到的方法。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerController {
  /**
   * 加载当前视图需要的数据。
   *
   * @param options - 可选项列表
   * @since 1.0.0
   */
  load(options: FileViewerMountOptions): Promise<void>
  /**
   * 更新指定记录。
   *
   * @param options - 可选项列表
   * @since 1.0.0
   */
  update(options?: FileViewerMountOptions): Promise<void>
  /**
   * 取消进行中的请求，卸载当前文档并释放 renderer 的 worker 等资源。
   *
   * @since 1.0.0
   */
  destroy(): void
}

/**
 * 完整版 IIFE 暴露在 window.FlyfishFileViewerWebFull 上的成员。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileViewerEngine {
  /**
   * 挂载图片预览组件。
   *
   * @param container - 容器
   * @param initialOptions - 初始化选项
   * @returns 类型为 `FileViewerController` 的结果
   * @since 1.0.0
   */
  mountViewer(container: HTMLElement, initialOptions?: FileViewerMountOptions): FileViewerController
  /**
   * 更新 DefaultFullAssetBaseUrl 配置。
   *
   * @param assetBaseUrl - 静态资源的基础地址
   * @since 1.0.0
   */
  setDefaultFullAssetBaseUrl(assetBaseUrl?: string | null): void
}

/**
 * 入口脚本加载失败的原因：超时、网络/SRI 校验失败、资源配置无效或脚本未暴露预期 API。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type FileViewerLoadErrorReason = 'timeout' | 'network' | 'invalid'

/**
 * FileViewerLoadError 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export class FileViewerLoadError extends Error {
  /**
   * 原因。
   *
   * @since 1.0.0
   */
  readonly reason: FileViewerLoadErrorReason

  /**
   * 初始化实例并保存调用方传入的配置。
   *
   * @param reason - 原因
   * @param message - 提示内容
   * @since 1.0.0
   */
  constructor(reason: FileViewerLoadErrorReason, message: string) {
    super(message)
    this.name = 'FileViewerLoadError'
    this.reason = reason
  }
}

/** 正在加载或已加载完成的引擎，失败时清空以便重试 */
let enginePromise: Promise<FileViewerEngine> | null = null

/**
 * 解析资源目录：未配置时使用固定版本 CDN；配置相对路径时按当前页面地址解析。
 *
 * @returns 组装后的配置对象
 * @since 1.0.0
 */
const resolveAssetSource = (): {
  /**
   * 基础地址。
   *
   * @since 1.0.0
   */
  baseUrl: string
  /**
   * 用于校验外部资源完整性的摘要。
   *
   * @since 1.0.0
   */
  integrity?: string
} => {
  const customBaseUrl = import.meta.env.VITE_FILE_VIEWER_ASSET_BASE_URL?.trim()
  if (!customBaseUrl) {
    return { baseUrl: DEFAULT_ASSET_BASE_URL, integrity: DEFAULT_ENTRY_INTEGRITY }
  }
  const normalized = customBaseUrl.endsWith('/') ? customBaseUrl : `${customBaseUrl}/`
  try {
    return { baseUrl: new URL(normalized, document.baseURI).href }
  } catch {
    throw new FileViewerLoadError('invalid', 'VITE_FILE_VIEWER_ASSET_BASE_URL 不是有效地址')
  }
}

/**
 * 读取已执行的入口脚本暴露的全局对象。
 *
 * @returns 类型为 `FileViewerEngine | undefined` 的结果
 * @since 1.0.0
 */
const readEngine = (): FileViewerEngine | undefined => {
  const engine = (
    window as Window & {
      /**
       * 浏览器加载的文件预览组件。
       *
       * @since 1.0.0
       */
      FlyfishFileViewerWebFull?: Partial<FileViewerEngine>
    }
  ).FlyfishFileViewerWebFull
  if (
    typeof engine?.mountViewer !== 'function' ||
    typeof engine.setDefaultFullAssetBaseUrl !== 'function'
  ) {
    return undefined
  }
  return engine as FileViewerEngine
}

/**
 * 注入入口脚本；失败或超时时移除 script，不切换到其他来源。
 *
 * @param baseUrl - 基础地址
 * @param integrity - 用于校验外部资源完整性的摘要
 * @returns 注入入口脚本；失败或超时时移除 script，不切换到其他来源的结果
 * @since 1.0.0
 */
const injectEntryScript = (baseUrl: string, integrity?: string) =>
  new Promise<FileViewerEngine>((resolve, reject) => {
    const script = document.createElement('script')
    const cleanup = () => {
      clearTimeout(timeoutId)
      script.onload = null
      script.onerror = null
    }
    const fail = (error: FileViewerLoadError) => {
      cleanup()
      script.remove()
      reject(error)
    }
    const timeoutId = setTimeout(
      () => fail(new FileViewerLoadError('timeout', 'File Viewer 入口脚本加载超时')),
      ENGINE_LOAD_TIMEOUT
    )

    script.onload = () => {
      const engine = readEngine()
      if (!engine) {
        fail(new FileViewerLoadError('invalid', 'File Viewer 入口脚本未提供预期的 API'))
        return
      }
      cleanup()
      resolve(engine)
    }
    script.onerror = () => fail(new FileViewerLoadError('network', 'File Viewer 入口脚本加载失败'))
    script.async = true
    if (integrity) {
      // SRI 要求以 CORS 方式请求，jsDelivr 返回 Access-Control-Allow-Origin: *
      script.crossOrigin = 'anonymous'
      script.integrity = integrity
    }
    script.dataset.fileViewerVersion = FILE_VIEWER_VERSION
    script.src = `${baseUrl}${ENTRY_SCRIPT_NAME}`
    document.head.appendChild(script)
  })

/**
 * 获取引擎并显式指定 renderer、worker、wasm 的资源目录，不依赖 document.currentScript 推断。
 *
 * @returns 异步操作完成后的结果
 * @since 1.0.0
 */
const initEngine = async () => {
  const { baseUrl, integrity } = resolveAssetSource()
  // 超时后被移除的脚本仍可能稍后执行完成，重试时直接复用，避免重复注入
  const engine = readEngine() || (await injectEntryScript(baseUrl, integrity))
  try {
    engine.setDefaultFullAssetBaseUrl(baseUrl)
  } catch {
    throw new FileViewerLoadError('invalid', 'File Viewer 资源目录设置失败')
  }
  return engine
}

/**
 * 加载 File Viewer 引擎。
 * 并发调用共享同一个 Promise；加载成功后再次打开直接复用；失败或超时后清空缓存，由调用方显式重试。
 * 所有失败都以 rejected Promise 返回，不会同步抛出。
 *
 * @returns 异步操作完成后的结果
 * @since 1.0.0
 */
export const loadFileViewerEngine = (): Promise<FileViewerEngine> => {
  if (!enginePromise) {
    const promise: Promise<FileViewerEngine> = initEngine().catch((error) => {
      if (enginePromise === promise) {
        enginePromise = null
      }
      throw error
    })
    enginePromise = promise
  }
  return enginePromise
}
