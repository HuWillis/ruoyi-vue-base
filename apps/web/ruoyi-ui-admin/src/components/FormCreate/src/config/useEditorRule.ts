import { generateUUID } from '@/utils'
import { localeProps, makeRequiredRule } from '@/components/FormCreate/src/utils'

/**
 * 提供 EditorRule 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useEditorRule = () => {
  const label = '富文本'
  const name = 'Editor'
  return {
    icon: 'icon-editor',
    label,
    name,
    /**
     * 构造表单设计器使用的字段规则。
     *
     * @returns 字段对应的表单规则
     * @since 1.0.0
     */
    rule() {
      return {
        type: name,
        field: generateUUID(),
        title: label,
        info: '',
        $required: false
      }
    },
    /**
     * 组装传递给组件的属性。
     *
     * @param _ - 回调签名中未使用的参数
     * @returns 组件的属性配置
     * @since 1.0.0
     */
    props(_, { t }) {
      return localeProps(t, name + '.props', [
        makeRequiredRule(),
        {
          type: 'input',
          field: 'height',
          title: '高度'
        },
        { type: 'switch', field: 'readonly', title: '是否只读' }
      ])
    }
  }
}
