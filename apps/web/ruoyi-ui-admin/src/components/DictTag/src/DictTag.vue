<script lang="tsx">
import { computed, defineComponent, PropType } from 'vue'
import { isHexColor } from '@/utils/color'
import { ElTag } from 'element-plus'
import { getDictObj } from '@/utils/dict'
import { isArray, isBoolean, isNumber, isString } from '@/utils/is'

export default defineComponent({
  name: 'DictTag',
  props: {
    type: {
      type: String as PropType<string>,
      required: true
    },
    value: {
      type: [String, Number, Boolean, Array],
      required: true
    },
    // 字符串分隔符 只有当 props.value 传入值为字符串时有效
    separator: {
      type: String as PropType<string>,
      default: ','
    },
    // 每个 tag 之间的间隔，默认为 5px，参考的 el-row 的 gutter
    gutter: {
      type: String as PropType<string>,
      default: '5px'
    }
  },
  /**
   * 初始化组件的响应式状态与事件处理器。
   *
   * @param props - 组件接收的属性
   * @returns 组件渲染函数或公开给模板的状态
   * @since 1.0.0
   */
  setup(props) {
    const valueArr = computed<string[]>(() => {
      // 1. 是 Number 类型和 Boolean 类型的情况
      if (isNumber(props.value) || isBoolean(props.value)) {
        return [String(props.value)]
      }
      // 优先识别完整的旧编码。只有未命中时才兼容分隔符拼接的多选值。
      else if (isString(props.value)) {
        if (
          !props.separator ||
          !props.value.includes(props.separator) ||
          getDictObj(props.type, props.value)
        ) {
          return [props.value]
        }
        return props.value.split(props.separator)
      }
      // 3. 数组
      else if (isArray(props.value)) {
        return props.value.map(String)
      }
      return []
    })
    const renderDictTag = () => {
      if (!props.type) {
        return null
      }
      // 解决自定义字典标签值为零时标签不渲染的问题
      if (props.value === undefined || props.value === null || props.value === '') {
        return null
      }

      return (
        <div
          class="dict-tag"
          style={{
            display: 'inline-flex',
            gap: props.gutter,
            justifyContent: 'center',
            alignItems: 'center'
          }}
        >
          {valueArr.value.map((value) => {
            const dict = getDictObj(props.type, value)
            if (!dict) return <ElTag type="info">{value}</ElTag>
            // 默认样式只在渲染时处理，避免改变共享字典。
            const tagType =
              dict.colorType + '' === 'primary' || dict.colorType + '' === 'default'
                ? undefined
                : dict.colorType || undefined
            return (
              // 添加标签的文字颜色为白色，解决自定义背景颜色时标签文字看不清的问题
              <ElTag
                style={dict.cssClass ? 'color: #fff' : ''}
                type={tagType}
                color={dict.cssClass && isHexColor(dict.cssClass) ? dict.cssClass : ''}
                disableTransitions={true}
              >
                {dict.label}
              </ElTag>
            )
          })}
        </div>
      )
    }
    return () => renderDictTag()
  }
})
</script>
