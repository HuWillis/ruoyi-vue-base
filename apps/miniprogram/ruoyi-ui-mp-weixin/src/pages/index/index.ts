// 旧基础库缺少分项系统接口，保留可读的升级提示。
const info = wx.getAppBaseInfo?.()

Page({
  data: {
    /** 当前基础库能否读取窗口和微信客户端信息。 */
    supported: Boolean(info && typeof wx.getWindowInfo === 'function'),
    /** 当前微信客户端的基础库版本。 */
    sdkVersion: info?.SDKVersion ?? '',
    /** 微信客户端使用的界面语言。 */
    language: info?.language ?? '',
    /** 当前可用窗口的逻辑像素尺寸，随分屏或旋转更新。 */
    viewport: ''
  },

  /**
   * 首次进入及重新显示时读取当前窗口。
   * @since 1.0.0
   */
  onShow() {
    this.updateViewport()
  },

  /**
   * 窗口尺寸改变时重新读取，避免沿用旧方向的数据。
   * @since 1.0.0
   */
  onResize() {
    this.updateViewport()
  },

  /**
   * 更新可视区域，仅在本机展示。
   * @since 1.0.0
   */
  updateViewport() {
    if (!this.data.supported) return
    const { windowWidth, windowHeight } = wx.getWindowInfo()
    this.setData({ viewport: `${windowWidth} × ${windowHeight} px` })
  }
})
