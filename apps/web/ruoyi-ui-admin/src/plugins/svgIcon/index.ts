import { addCollection, iconLoaded } from '@iconify/vue'
import { collections, offline } from 'virtual:offline-icons'
import { reactive } from 'vue'

collections.forEach((collection) => addCollection(collection))

export const isOfflineIcon = offline

// 内置菜单图标按集合加载。离线模式下其余图标只读取构建期生成的本地子集。
const loaders = new Map<string, () => Promise<void>>([
  [
    'ep',
    async () => {
      addCollection((await import('@iconify/json/json/ep.json')).default)
    }
  ],
  [
    'fa',
    async () => {
      addCollection((await import('@iconify/json/json/fa.json')).default)
    }
  ],
  [
    'fa-solid',
    async () => {
      addCollection((await import('@iconify/json/json/fa-solid.json')).default)
    }
  ],
  [
    'offline',
    async () => {
      const icons = await import('virtual:offline-icons/deferred')
      icons.collections.forEach((collection) => addCollection(collection))
    }
  ]
])
const loaded = reactive(new Set<string>())
const pending = new Map<string, Promise<void>>()

const getPack = (name: string) => {
  const prefix = name.split(':', 1)[0]
  return loaders.has(prefix) && prefix !== 'offline' ? prefix : offline ? 'offline' : undefined
}

/**
 * 等待本地图标注册期间保留占位，避免 Iconify 向公网发起请求。
 *
 * @param name - 去除组件前缀的图标名
 * @returns 是否显示同尺寸的占位
 * @since 1.0.0
 */
export const needsLocalIcon = (name?: string) => {
  if (!name || iconLoaded(name)) return false
  const pack = getPack(name)
  return !!pack && (!loaded.has(pack) || offline)
}

/**
 * 合并同一集合的并发请求。加载失败不阻断菜单，下次挂载时允许重试。
 *
 * @param name - 去除组件前缀的图标名
 * @since 1.0.0
 */
export const loadLocalIcon = async (name: string) => {
  const pack = getPack(name)
  if (!pack) return
  const load = loaders.get(pack)
  if (load && !loaded.has(pack)) {
    if (!pending.has(pack)) {
      const task = load()
        .then(() => {
          loaded.add(pack)
        })
        .catch((error) => console.error('本地图标集加载失败', pack, error))
        .finally(() => pending.delete(pack))
      pending.set(pack, task)
    }
    await pending.get(pack)
  }
  if (offline && !iconLoaded(name)) warnUnavailableIcon(name)
}

const warnedIcons = new Set<string>()

/**
 * 离线模式缺少图标时，开发环境每个名称只提示一次。
 *
 * @param name - 名称
 * @since 1.0.0
 */
export const warnUnavailableIcon = (name?: string) => {
  if (!import.meta.env.DEV || !name || warnedIcons.has(name)) return
  warnedIcons.add(name)
  console.warn(
    `[Icon] 离线图标模式未包含图标 "${name}"：请在源码中以字面量引用，或加入 VITE_OFFLINE_ICONS 后重新构建`
  )
}
