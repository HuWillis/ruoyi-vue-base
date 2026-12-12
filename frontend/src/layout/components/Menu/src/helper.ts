/**
 * 仅包含一个可见子项的菜单结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type OnlyOneChildType = AppRouteRecordRaw & {
  /**
   * 是否启用 noShowingChildren。
   *
   * @since 1.0.0
   */
  noShowingChildren?: boolean
}

/**
 * HasOneShowingChild 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface HasOneShowingChild {
  /**
   * 处理 eShowingChild 事件的回调。
   *
   * @since 1.0.0
   */
  oneShowingChild?: boolean
  /**
   * 处理 lyOneChild 事件的回调。
   *
   * @since 1.0.0
   */
  onlyOneChild?: OnlyOneChildType
}

/**
 * 判断菜单是否只有一个可见子项。
 *
 * @param children - 下级节点列表
 * @param parent - 父节点信息
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const hasOneShowingChild = (
  children: AppRouteRecordRaw[] = [],
  parent: AppRouteRecordRaw
): HasOneShowingChild => {
  const showingChildren = children.filter((v) => {
    return !v.meta?.hidden
  })

  // When there is only one child router, the child router is displayed by default
  if (showingChildren.length === 1) {
    return {
      oneShowingChild: true,
      onlyOneChild: showingChildren[0]
    }
  }

  // Show parent if there are no child router to display
  if (!showingChildren.length) {
    return {
      oneShowingChild: true,
      onlyOneChild: { ...parent, path: '', noShowingChildren: true }
    }
  }

  return {
    oneShowingChild: false
  }
}
