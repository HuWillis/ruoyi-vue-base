import type Cropper from 'cropperjs'

/**
 * CropendResult 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface CropendResult {
  /**
   * 图片的Base64编码。
   *
   * @since 1.0.0
   */
  imgBase64: string
  /**
   * 图片信息。
   *
   * @since 1.0.0
   */
  imgInfo: {
    /**
     * 横向坐标。
     *
     * @since 1.0.0
     */
    x: number
    /**
     * 纵向坐标。
     *
     * @since 1.0.0
     */
    y: number
    /**
     * 显示宽度。
     *
     * @since 1.0.0
     */
    width: number
    /**
     * 显示高度。
     *
     * @since 1.0.0
     */
    height: number
  }
}

export type { Cropper }
