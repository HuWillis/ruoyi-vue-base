/**
 * ImageViewerProps 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ImageViewerProps {
  /**
   * 地址列表。
   *
   * @since 1.0.0
   */
  urlList?: string[]
  /**
   * 界面层叠顺序。
   *
   * @since 1.0.0
   */
  zIndex?: number
  /**
   * 初始展示项的索引。
   *
   * @since 1.0.0
   */
  initialIndex?: number
  /**
   * 是否允许循环切换。
   *
   * @since 1.0.0
   */
  infinite?: boolean
  /**
   * 点击遮罩时是否关闭。
   *
   * @since 1.0.0
   */
  hideOnClickModal?: boolean
  /**
   * 是否将浮层挂载到外部容器。
   *
   * @since 1.0.0
   */
  teleported?: boolean
  /**
   * 是否显示。
   *
   * @since 1.0.0
   */
  show?: boolean
}
