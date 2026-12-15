declare module 'vue' {
  /**
   * 模板可直接引用的全局组件。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  export interface GlobalComponents {
    /**
     * 图标。
     *
     * @since 1.0.0
     */
    Icon: (typeof import('@/components/Icon'))['Icon']
    /**
     * 字典Tag。
     *
     * @since 1.0.0
     */
    DictTag: (typeof import('@/components/DictTag'))['DictTag']
    /**
     * 权限。
     *
     * @since 1.0.0
     */
    Permission: (typeof import('@/components/Permission'))['Permission']
  }
}

export {}
