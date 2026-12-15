import { generateUUID } from '@/utils'
import { localeProps, makeRequiredRule } from '@/components/FormCreate/src/utils'
import { selectRule } from '@/components/FormCreate/src/config/selectRule'
import { SelectRuleOption } from '@/components/FormCreate/src/type'
import { cloneDeep } from 'lodash-es'

/**
 * 通用选择器规则 hook。
 *
 * @param option - 规则配置
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useSelectRule = (option: SelectRuleOption) => {
  const label = option.label
  const name = option.name
  const rules = cloneDeep(selectRule)
  return {
    icon: option.icon,
    label,
    name,
    event: option.event,
    /**
     * 构造表单设计器使用的字段规则。
     *
     * @returns 字段对应的表单规则
     * @since 1.0.0
     */
    rule() {
      // 构建基础规则
      const baseRule: any = {
        type: name,
        field: generateUUID(),
        title: label,
        info: '',
        $required: false
      }
      // 将自定义 props 的默认值添加到 rule 的 props 中
      if (option.props && option.props.length > 0) {
        baseRule.props = {}
        option.props.forEach((prop: any) => {
          if (prop.field && prop.value !== undefined) {
            baseRule.props[prop.field] = prop.value
          }
        })
      }
      return baseRule
    },
    /**
     * 组装传递给组件的属性。
     *
     * @param _ - 回调签名中未使用的参数
     * @returns 组件的属性配置
     * @since 1.0.0
     */
    props(_, { t }) {
      if (!option.props) {
        option.props = []
      }
      return localeProps(t, name + '.props', [makeRequiredRule(), ...option.props, ...rules])
    }
  }
}
