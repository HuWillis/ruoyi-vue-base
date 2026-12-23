import { generateUUID } from '@/utils'
import * as DictDataApi from '@/api/system/dict/dict.type'
import { localeProps, makeRequiredRule } from '@/components/FormCreate/src/utils'
import { selectRule } from '@/components/FormCreate/src/config/selectRule'
import { cloneDeep } from 'lodash-es'

/**
 * 字典选择器规则，如果规则使用到动态数据则需要单独配置不能使用 useSelectRule。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useDictSelectRule = () => {
  const label = '字典选择器'
  const name = 'DictSelect'
  // 字典选项由服务端维护，普通下拉框仍可独立配置自建选项。
  const rules = cloneDeep(selectRule.filter((rule) => rule.field !== 'allowCreate'))
  const dictOptions = ref<
    {
      /**
       * 界面显示的标签。
       *
       * @since 1.0.0
       */
      label: string
      /**
       * 当前取值。
       *
       * @since 1.0.0
       */
      value: string
      /** 已停用的类型只能回显。 */
      disabled: boolean
    }[]
  >([]) // 字典类型下拉数据
  onMounted(async () => {
    const data = await DictDataApi.getSimpleDictTypeList()
    if (!data || data.length === 0) {
      return
    }
    dictOptions.value =
      data?.map((item: DictDataApi.DictTypeVO) => ({
        label: `${item.name}（${item.type}）`,
        value: item.type,
        disabled: item.status === 1
      })) ?? []
  })
  return {
    icon: 'icon-doc-text',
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
          type: 'select',
          field: 'dictType',
          title: '字典类型',
          value: '',
          options: dictOptions.value
        },
        {
          type: 'select',
          field: 'valueType',
          title: '字典值类型',
          value: 'str',
          options: [
            { label: '数字', value: 'int' },
            { label: '字符串', value: 'str' },
            { label: '布尔值', value: 'bool' }
          ]
        },
        ...rules
      ])
    }
  }
}
