import router from '@/router'
import type { RouteLocationNormalizedLoaded } from 'vue-router'
import { getRawRoute } from '@/utils/routerHelper'
import { defineStore } from 'pinia'
import { store } from '../index'
import { findIndex } from '@/utils'
import { useUserStoreWithOut } from './user'

/**
 * 标签视图状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TagsViewState {
  /**
   * 已打开的标签页。
   *
   * @since 1.0.0
   */
  visitedViews: RouteLocationNormalizedLoaded[]
  /**
   * 保留组件实例的页面集合。
   *
   * @since 1.0.0
   */
  cachedViews: Set<string>
  /**
   * 当前选中的标签页。
   *
   * @since 1.0.0
   */
  selectedTag?: RouteLocationNormalizedLoaded
}

export const useTagsViewStore = defineStore('tagsView', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: (): TagsViewState => ({
    visitedViews: [],
    cachedViews: new Set(),
    selectedTag: undefined
  }),
  getters: {
    /**
     * 读取 VisitedViews 信息。
     *
     * @returns  VisitedViews 信息
     * @since 1.0.0
     */
    getVisitedViews(): RouteLocationNormalizedLoaded[] {
      return this.visitedViews
    },
    /**
     * 读取 CachedViews 信息。
     *
     * @returns  CachedViews 信息
     * @since 1.0.0
     */
    getCachedViews(): string[] {
      return Array.from(this.cachedViews)
    },
    /**
     * 获取当前选中的标签页。
     *
     * @returns 当前选中的标签页
     * @since 1.0.0
     */
    getSelectedTag(): RouteLocationNormalizedLoaded | undefined {
      return this.selectedTag
    }
  },
  actions: {
    /**
     * 添加标签页并缓存对应视图。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    addView(view: RouteLocationNormalizedLoaded): void {
      this.addVisitedView(view)
      this.addCachedView()
    },
    /**
     * 新增标签页。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    addVisitedView(view: RouteLocationNormalizedLoaded) {
      if (this.visitedViews.some((v) => v.fullPath === view.fullPath)) return
      if (view.meta?.noTagsView) return
      const visitedView = Object.assign({}, view, { title: view.meta?.title || 'no-name' })

      if (visitedView.meta) {
        const titleSuffixList: string[] = []
        this.visitedViews.forEach((v) => {
          if (v.path === visitedView.path && v.meta?.title === visitedView.meta?.title) {
            titleSuffixList.push(v.meta?.titleSuffix || '1')
          }
        })
        if (titleSuffixList.length) {
          let titleSuffix = 1
          while (titleSuffixList.includes(`${titleSuffix}`)) {
            titleSuffix += 1
          }
          visitedView.meta.titleSuffix = titleSuffix === 1 ? undefined : `${titleSuffix}`
        }
      }

      this.visitedViews.push(visitedView)
    },
    /**
     * 新增缓存。
     *
     * @since 1.0.0
     */
    addCachedView() {
      const cacheMap: Set<string> = new Set()
      for (const v of this.visitedViews) {
        const item = getRawRoute(v)
        // 空路由项（null / undefined）直接跳过，避免读取 meta、name 时报错
        if (!item) {
          continue
        }
        const needCache = !item.meta?.noCache
        if (!needCache) {
          continue
        }
        // 无名称（undefined / 空字符串，如兜底 404 路由）的路由无法被 KeepAlive 按名称匹配，不加入缓存列表
        const name = item.name
        if (typeof name !== 'string' || !name) {
          continue
        }
        cacheMap.add(name)
      }
      if (Array.from(this.cachedViews).sort().toString() === Array.from(cacheMap).sort().toString())
        return
      this.cachedViews = cacheMap
    },
    /**
     * 删除某个。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delView(view: RouteLocationNormalizedLoaded) {
      this.delVisitedView(view)
      this.addCachedView()
    },
    /**
     * 关闭指定标签页。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delVisitedView(view: RouteLocationNormalizedLoaded) {
      for (const [i, v] of this.visitedViews.entries()) {
        if (v.fullPath === view.fullPath) {
          this.visitedViews.splice(i, 1)
          break
        }
      }
    },
    /**
     * 删除缓存（按路由名）：传入 view 时删除该页的缓存，未传入时删除当前路由的缓存。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delCachedView(view?: RouteLocationNormalizedLoaded) {
      const route = view || router.currentRoute.value
      const index = findIndex<string>(this.getCachedViews, (v) => v === route.name)
      // 需要注释，解决“标签页刷新无效”。相关案例：https://github.com/yudaocode/yudao-ui-admin-vue3/issues/180
      // for (const v of this.visitedViews) {
      //   if (v.name === route.name) {
      //     return
      //   }
      // }
      if (index > -1) {
        this.cachedViews.delete(this.getCachedViews[index])
      }
    },
    // view 的路由名是否只对应一个缓存实例：AppView 的 KeepAlive 以 meta.viewKey || fullPath 为 key、
    /**
     * 按路由名 include，同名多个实例（如同一路径不同 query）时按名删除缓存会一并清掉其它实例。
     *
     * @param view - 目标视图
     * @returns 满足条件时返回 true，否则返回 false
     * @since 1.0.0
     */
    isSingleCachedInstance(view: RouteLocationNormalizedLoaded): boolean {
      const keys = new Set<string>([view.meta?.viewKey || view.fullPath])
      for (const v of this.visitedViews) {
        const item = getRawRoute(v)
        if (!item || item.meta?.noCache || item.name !== view.name) {
          continue
        }
        keys.add(v.meta?.viewKey || v.fullPath)
      }
      return keys.size === 1
    },
    /**
     * 清理全部视图缓存和标签页。
     *
     * @since 1.0.0
     */
    delAllViews() {
      this.delAllVisitedViews()
      this.addCachedView()
    },
    /**
     * 关闭所有标签页。
     *
     * @since 1.0.0
     */
    delAllVisitedViews() {
      const userStore = useUserStoreWithOut()

      // const affixTags = this.visitedViews.filter((tag) => tag.meta.affix)
      // 使用 isSetUser 判断登录态：resetState 后 user 仍是非空对象，不能用 getUser 判断
      this.visitedViews = userStore.getIsSetUser
        ? this.visitedViews.filter((tag) => tag?.meta?.affix)
        : []
    },
    /**
     * 删除其他。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delOthersViews(view: RouteLocationNormalizedLoaded) {
      this.delOthersVisitedViews(view)
      this.addCachedView()
    },
    /**
     * 关闭其他标签页。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delOthersVisitedViews(view: RouteLocationNormalizedLoaded) {
      this.visitedViews = this.visitedViews.filter((v) => {
        return v?.meta?.affix || v.fullPath === view.fullPath
      })
    },
    /**
     * 删除左侧。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delLeftViews(view: RouteLocationNormalizedLoaded) {
      const index = findIndex<RouteLocationNormalizedLoaded>(
        this.visitedViews,
        (v) => v.fullPath === view.fullPath
      )
      if (index > -1) {
        this.visitedViews = this.visitedViews.filter((v, i) => {
          return v?.meta?.affix || v.fullPath === view.fullPath || i > index
        })
        this.addCachedView()
      }
    },
    /**
     * 删除右侧。
     *
     * @param view - 目标视图
     * @since 1.0.0
     */
    delRightViews(view: RouteLocationNormalizedLoaded) {
      const index = findIndex<RouteLocationNormalizedLoaded>(
        this.visitedViews,
        (v) => v.fullPath === view.fullPath
      )
      if (index > -1) {
        this.visitedViews = this.visitedViews.filter((v, i) => {
          return v?.meta?.affix || v.fullPath === view.fullPath || i < index
        })
        this.addCachedView()
      }
    },
    /**
     * 设置当前选中的 tag。
     *
     * @param tag - 标签标识
     * @since 1.0.0
     */
    setSelectedTag(tag: RouteLocationNormalizedLoaded) {
      this.selectedTag = tag
    },
    // 设置 tag 标题：显式传入 path（含空字符串）时修改该 path 的第一个 tag；
    /**
     * 未传入（undefined / null）时修改当前选中的 tag，没有选中的 tag 则不修改。
     *
     * @param title - 显示标题
     * @param path - 访问路径
     * @since 1.0.0
     */
    setTitle(title: string, path?: string) {
      const selectedTag = this.selectedTag
      if (path == null && !selectedTag) return
      const isTarget = (v: RouteLocationNormalizedLoaded) => {
        if (path != null) return v.path === path
        // 芋道同一路径、不同 query 的页面各自成 tag，当前 tag 按 fullPath 定位；没有 fullPath 的自建 tag 回退按 path
        return selectedTag?.fullPath
          ? v.fullPath === selectedTag.fullPath
          : v.path === selectedTag?.path
      }
      for (const v of this.visitedViews) {
        if (isTarget(v)) {
          v.meta.title = title
          // 沿用历史契约：setTitle 的标题与静态路由一样经 t 展示，不再沿用后端菜单原文标记
          v.meta.titleSource = undefined
          break
        }
      }
    }
  },
  persist: false
})

/**
 * 提供 TagsViewStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useTagsViewStoreWithOut = () => {
  return useTagsViewStore(store)
}
