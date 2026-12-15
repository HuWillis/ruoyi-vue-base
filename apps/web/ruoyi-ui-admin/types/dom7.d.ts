declare module 'dom7' {
  /**
   * Dom7元素选择与操作接口。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface Dom7Static {
    /**
     * 待执行的回调函数。
     *
     * @since 1.0.0
     */
    fn: Record<string, any>
    (...args: any[]): any
  }

  const dom7: Dom7Static
  export default dom7

  export const append: any
  export const on: any
  export const hide: any
  export const click: any
  /**
   * Dom7包装的元素集合。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  export type Dom7Array = any
}
