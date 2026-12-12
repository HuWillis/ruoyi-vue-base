import type { LayoutRenderMode, LayoutType, VbenLayoutType } from '@/types/layout'

const DEFAULT_LAYOUT: VbenLayoutType = 'sidebar-nav'

const LEGACY_LAYOUT_MAP: Record<string, VbenLayoutType> = {
  classic: 'sidebar-nav',
  cutMenu: 'sidebar-mixed-nav',
  top: 'header-nav',
  topLeft: 'header-sidebar-nav'
}

const RENDER_MODE_MAP: Record<VbenLayoutType, LayoutRenderMode> = {
  'header-mixed-nav': 'cutMenu',
  'header-nav': 'top',
  'header-sidebar-nav': 'topLeft',
  'mixed-nav': 'topLeft',
  'sidebar-mixed-nav': 'cutMenu',
  'sidebar-nav': 'classic'
}

const VBEN_LAYOUTS = Object.keys(RENDER_MODE_MAP)

/**
 * 将旧版布局值映射为当前支持的布局。
 *
 * @param layout - 布局方式
 * @returns 兼容当前版本的布局标识
 * @since 1.0.0
 */
export const normalizeLayout = (layout?: LayoutType | string | null): VbenLayoutType => {
  if (!layout) {
    return DEFAULT_LAYOUT
  }
  if (VBEN_LAYOUTS.includes(layout)) {
    return layout as VbenLayoutType
  }
  return LEGACY_LAYOUT_MAP[layout] || DEFAULT_LAYOUT
}

/**
 * 读取 LayoutRenderMode 信息。
 *
 * @param layout - 布局方式
 * @returns  LayoutRenderMode 信息
 * @since 1.0.0
 */
export const getLayoutRenderMode = (layout?: LayoutType | string | null): LayoutRenderMode => {
  return RENDER_MODE_MAP[normalizeLayout(layout)]
}

/**
 * 判断是否符合 HeaderNavLayout 条件。
 *
 * @param layout - 布局方式
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isHeaderNavLayout = (layout?: LayoutType | string | null): boolean => {
  return normalizeLayout(layout) === 'header-nav'
}

/**
 * 判断是否符合 HorizontalMenuLayout 条件。
 *
 * @param layout - 布局方式
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isHorizontalMenuLayout = (layout?: LayoutType | string | null): boolean => {
  const normalized = normalizeLayout(layout)
  return (
    normalized === 'header-nav' || normalized === 'mixed-nav' || normalized === 'header-mixed-nav'
  )
}

/**
 * 判断是否符合 MixedNavLayout 条件。
 *
 * @param layout - 布局方式
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isMixedNavLayout = (layout?: LayoutType | string | null): boolean => {
  return normalizeLayout(layout) === 'mixed-nav'
}

/**
 * 判断是否符合 HeaderMixedNavLayout 条件。
 *
 * @param layout - 布局方式
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isHeaderMixedNavLayout = (layout?: LayoutType | string | null): boolean => {
  return normalizeLayout(layout) === 'header-mixed-nav'
}

/**
 * 判断是否符合 TwoColumnLayout 条件。
 *
 * @param layout - 布局方式
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isTwoColumnLayout = (layout?: LayoutType | string | null): boolean => {
  const normalized = normalizeLayout(layout)
  return normalized === 'sidebar-mixed-nav' || normalized === 'header-mixed-nav'
}

/**
 * 获取根节点路径。
 *
 * @param path - 访问路径
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const getRootPath = (path = '/'): string => {
  if (!path || path === '/') {
    return '/'
  }
  const segments = path.split('/').filter(Boolean)
  return segments.length ? `/${segments[0]}` : '/'
}
