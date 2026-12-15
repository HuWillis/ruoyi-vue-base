/**
 * 二维码标识图。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface QrcodeLogo {
  /**
   * 源数据。
   *
   * @since 1.0.0
   */
  src?: string
  /**
   * 标识图的尺寸。
   *
   * @since 1.0.0
   */
  logoSize?: number
  /**
   * 背景颜色。
   *
   * @since 1.0.0
   */
  bgColor?: string
  /**
   * 边框宽度。
   *
   * @since 1.0.0
   */
  borderSize?: number
  /**
   * 跨域资源的加载方式。
   *
   * @since 1.0.0
   */
  crossOrigin?: string
  /**
   * 边框圆角半径。
   *
   * @since 1.0.0
   */
  borderRadius?: number
  /**
   * 标识图圆角半径。
   *
   * @since 1.0.0
   */
  logoRadius?: number
}
