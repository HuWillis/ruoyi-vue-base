import { existsSync, readdirSync, readFileSync } from 'fs'
import { createRequire } from 'module'
import { basename, dirname, extname, join, resolve } from 'path'
import type { Plugin, ResolvedConfig } from 'vite'

// 离线图标子集：
// 仅 VITE_USE_ONLINE_ICON=false 时，构建期扫描 src 中以字面量出现的 `prefix:name`（兼容 vi- 前缀）
// 及 VITE_OFFLINE_ICONS 显式配置的名称，从 @iconify/json 中取出这些图标组成子集，由 virtual:offline-icons
// 区分登录页及延迟注册的业务图标。不使用 Uno presetIcons，避免整集合打包与业务图标改名。
// dev 下子集在启动时生成，新增源码图标需重启 dev 才会包含。

const VIRTUAL_ID = 'virtual:offline-icons'
const DEFERRED_ID = 'virtual:offline-icons/deferred'
// 图标选择器支持这三个完整集合，除登录页使用的图标外，按集合异步注册。
const LOCAL_PACKS = new Set(['ep', 'fa', 'fa-solid'])

// 图标名前缀，与 Icon.vue 的解析规则一致
const ICON_PREFIX = 'vi-'

// 扫描的源码类型
const SCAN_EXTENSIONS = ['.vue', '.ts', '.tsx', '.js', '.jsx']

// 图标名称：prefix:name，二者均为小写字母、数字以'-'连接（Iconify 命名规则）
const NAME_PART = '[a-z0-9]+(?:-[a-z0-9]+)*'
const ICON_NAME_REG = new RegExp(`(?<![\\w:-])(${NAME_PART}):(${NAME_PART})(?![\\w:-])`, 'g')
const CONFIG_NAME_REG = new RegExp(`^(${NAME_PART}):(${NAME_PART})$`)

// 子集保留的集合级属性：默认尺寸与偏移
const COLLECTION_PROPS = ['width', 'height', 'left', 'top']

/**
 * 离线图标集合。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface IconifyCollection {
  /**
   * 前缀。
   *
   * @since 1.0.0
   */
  prefix: string
  /**
   * 可用的图标集合。
   *
   * @since 1.0.0
   */
  icons: Record<string, Record<string, unknown>>
  /**
   * 图标别名映射。
   *
   * @since 1.0.0
   */
  aliases?: Record<
    string,
    {
      /**
       * 父节点信息。
       *
       * @since 1.0.0
       */
      parent: string
    } & Record<string, unknown>
  >
  [key: string]: unknown
}

/**
 * 离线图标加载结果。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface OfflineIconsResult {
  /**
   * 集合列表。
   *
   * @since 1.0.0
   */
  collections: IconifyCollection[]
  /** 账号登录和语言切换在首屏使用的图标。 */
  initial: IconifyCollection[]
  /**
   * 图标数量。
   *
   * @since 1.0.0
   */
  iconCount: number
  /**
   * 额外加载的图标数量。
   *
   * @since 1.0.0
   */
  extraCount: number
}

/**
 * 递归列出目录下需要扫描的文件。
 *
 * @param dir - 相对项目根目录的路径
 * @param files - 文件
 * @returns 类型为 `string[]` 的结果
 * @since 1.0.0
 */
const listFiles = (dir: string, files: string[] = []): string[] => {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    // 不跟随源码符号链接，避免目录环路或扫描项目外内容。
    if (entry.isSymbolicLink()) continue
    const file = join(dir, entry.name)
    if (entry.isDirectory()) {
      if (entry.name !== 'node_modules') listFiles(file, files)
    } else if (entry.isFile() && SCAN_EXTENSIONS.includes(extname(entry.name))) {
      files.push(file)
    }
  }
  return files
}

/**
 * 去掉一次 vi- 前缀；去掉后不是已安装的集合时保持原样。
 *
 * @param prefix - 前缀
 * @param available - 当前可用项
 * @returns 前缀
 * @since 1.0.0
 */
const normalizePrefix = (prefix: string, available: Set<string>) => {
  if (prefix.startsWith(ICON_PREFIX)) {
    const stripped = prefix.slice(ICON_PREFIX.length)
    if (!available.has(prefix) && available.has(stripped)) return stripped
  }
  return prefix
}

/**
 * 创建离线图标打包插件。
 *
 * @param env - 构建环境参数
 * @returns 离线图标插件实例
 * @since 1.0.0
 */
export const createOfflineIconsPlugin = (env: Record<string, string> = {}): Plugin => {
  const enabled = env.VITE_USE_ONLINE_ICON === 'false'
  const root = process.cwd()
  let config: ResolvedConfig | undefined
  let result: OfflineIconsResult | undefined

  const generate = (): OfflineIconsResult => {
    // 定位 @iconify/json 的 json 目录
    let jsonDir: string
    try {
      const require = createRequire(resolve(root, 'package.json'))
      jsonDir = join(dirname(require.resolve('@iconify/json/package.json')), 'json')
    } catch {
      throw new Error('[offline-icons] 未找到 @iconify/json，无法生成离线图标')
    }
    const available = new Set(
      readdirSync(jsonDir)
        .filter((name) => name.endsWith('.json'))
        .map((name) => name.slice(0, -'.json'.length))
    )
    const cache = new Map<string, IconifyCollection>()
    const loadCollection = (prefix: string) => {
      let data = cache.get(prefix)
      if (!data) {
        data = JSON.parse(
          readFileSync(join(jsonDir, `${prefix}.json`), 'utf-8')
        ) as IconifyCollection
        cache.set(prefix, data)
      }
      return data
    }
    const hasIcon = (prefix: string, name: string) => {
      const data = loadCollection(prefix)
      return (
        Object.hasOwn(data.icons, name) || !!(data.aliases && Object.hasOwn(data.aliases, name))
      )
    }

    // prefix -> 图标名称集合
    const picked = new Map<string, Set<string>>()
    const initial = new Map<string, Set<string>>()
    const pick = (prefix: string, name: string, first = false) => {
      if (!first && LOCAL_PACKS.has(prefix)) return
      const target = first ? initial : picked
      let names = target.get(prefix)
      if (!names) target.set(prefix, (names = new Set()))
      names.add(name)
    }

    // 1. 源码字面量：集合与图标都存在才收录，其它形如 a:b 的字符串忽略
    const srcDir = resolve(root, 'src')
    for (const file of existsSync(srcDir) ? listFiles(srcDir) : []) {
      const first = [
        'LoginForm.vue',
        'LoginLayout.vue',
        'LocaleDropdown.vue',
        'ThemeSwitch.vue'
      ].includes(basename(file))
      const content = readFileSync(file, 'utf-8')
      for (const match of content.matchAll(ICON_NAME_REG)) {
        const prefix = normalizePrefix(match[1], available)
        if (available.has(prefix) && hasIcon(prefix, match[2])) pick(prefix, match[2], first)
      }
    }

    // 2. VITE_OFFLINE_ICONS：逗号分隔的 prefix:name，用于后台菜单、运行时拼接等源码中没有字面量的图标；
    // 严格校验，任一项无效即报错，避免离线时静默缺图
    const invalid: string[] = []
    let extraCount = 0
    for (const raw of (env.VITE_OFFLINE_ICONS || '').split(',')) {
      const value = raw.trim()
      if (!value) continue
      const match = CONFIG_NAME_REG.exec(value)
      const prefix = match ? normalizePrefix(match[1], available) : ''
      if (!match) {
        invalid.push(`${value}（格式应为 prefix:name）`)
      } else if (!available.has(prefix)) {
        invalid.push(`${value}（@iconify/json 中不存在图标集 ${prefix}）`)
      } else if (!hasIcon(prefix, match[2])) {
        invalid.push(`${value}（图标集 ${prefix} 中不存在图标 ${match[2]}）`)
      } else {
        pick(prefix, match[2])
        extraCount++
      }
    }
    if (invalid.length) {
      throw new Error(
        `[offline-icons] VITE_OFFLINE_ICONS 包含无效图标：\n  ${invalid.join('\n  ')}`
      )
    }

    // 3. 生成子集：图标本身、别名及其父级链（保留别名上的 rotate/hFlip/vFlip 等变换），以及集合级默认尺寸
    let iconCount = 0
    const subsetFor = ([prefix, names]: [string, Set<string>]) => {
      const data = loadCollection(prefix)
      const subset: IconifyCollection = { prefix, icons: {} }
      for (const key of COLLECTION_PROPS) {
        if (data[key] !== undefined) subset[key] = data[key]
      }
      const addName = (name: string) => {
        if (
          Object.hasOwn(subset.icons, name) ||
          (subset.aliases && Object.hasOwn(subset.aliases, name))
        )
          return
        if (Object.hasOwn(data.icons, name)) {
          subset.icons[name] = data.icons[name]
          return
        }
        const alias =
          data.aliases && Object.hasOwn(data.aliases, name) ? data.aliases[name] : undefined
        if (alias) {
          subset.aliases = subset.aliases || {}
          subset.aliases[name] = alias
          addName(alias.parent)
        }
      }
      for (const name of [...names].sort()) addName(name)
      iconCount += names.size
      return subset
    }
    const loginIcons = [...initial].map(subsetFor)
    const collections = [...picked].sort(([a], [b]) => a.localeCompare(b)).map(subsetFor)
    return { initial: loginIcons, collections, iconCount, extraCount }
  }

  return {
    name: 'yudao:offline-icons',
    /**
     * 读取Vite解析后的最终配置。
     *
     * @param resolvedConfig - 解析后的构建配置
     * @since 1.0.0
     */
    configResolved(resolvedConfig) {
      config = resolvedConfig
    },
    /**
     * 构建起始位置。
     *
     * @since 1.0.0
     */
    buildStart() {
      if (!enabled || result) return
      result = generate()
      config?.logger.info(
        `[offline-icons] 离线图标子集：${result.iconCount} 个图标` +
          `（VITE_OFFLINE_ICONS 有效项 ${result.extraCount} 个）`
      )
    },
    /**
     * 解析模块导入标识。
     *
     * @param id - 记录编号
     * @returns 解析模块导入标识的结果
     * @since 1.0.0
     */
    resolveId(id) {
      return id === VIRTUAL_ID || id === DEFERRED_ID ? '\0' + id : undefined
    },
    /**
     * 加载当前视图需要的数据。
     *
     * @param id - 记录编号
     * @returns 加载当前视图需要的数据的结果
     * @since 1.0.0
     */
    load(id) {
      const deferred = id === '\0' + DEFERRED_ID
      if (!deferred && id !== '\0' + VIRTUAL_ID) return
      if (!enabled) return 'export const offline = false\nexport const collections = []\n'
      if (!result) result = generate()
      const icons = deferred ? result.collections : result.initial
      return `export const offline = true\nexport const collections = ${JSON.stringify(icons)}\n`
    }
  }
}
