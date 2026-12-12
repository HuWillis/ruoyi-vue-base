import { VueTypeValidableDef, VueTypesInterface, createTypes, toValidableType } from 'vue-types'
import { CSSProperties } from 'vue'

/**
 * 组件属性的运行时类型定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type PropTypes = VueTypesInterface & {
  /**
   * 自定义样式。
   *
   * @since 1.0.0
   */
  readonly style: VueTypeValidableDef<CSSProperties>
}
const newPropTypes = createTypes({
  func: undefined,
  bool: undefined,
  string: undefined,
  number: undefined,
  object: undefined,
  integer: undefined
}) as PropTypes

/**
 * propTypes 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class propTypes extends newPropTypes {
  /**
   * 计算当前元素的样式。
   *
   * @returns 计算当前元素的样式的结果
   * @since 1.0.0
   */
  static get style() {
    return toValidableType('style', {
      type: [String, Object]
    })
  }
}

export { propTypes }
