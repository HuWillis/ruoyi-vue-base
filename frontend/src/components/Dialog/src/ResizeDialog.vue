<script lang="ts" setup>
import { useId } from 'vue'
import { isNumber } from '@/utils/is'
import { useDesign } from '@/hooks/web/useDesign'
import Dialog from './Dialog.vue'
import { useResize } from './useResize'

/**
 * 可拖拽边缘调整宽高的对话框
 *
 * 基于本地 Dialog，标题、全屏、底部按钮、loading 等属性与插槽原样透传；内容区固定开启滚动，
 * 拖拽调整的是 Dialog 的 width 与 maxHeight。不替换、不修改原 Dialog
 */
defineOptions({ name: 'ResizeDialog', inheritAttrs: false })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue: { type: Boolean, default: false },
  /**
   * 初始宽度 40%、内容区初始高度 400px：保留本组件原有兼容默认值（不随 Dialog 回落 50%）
   *
   * @since 1.0.0
   */
  width: { type: [String, Number], default: '40%' },
  /**
   * 最大高度。
   *
   * @since 1.0.0
   */
  maxHeight: { type: [String, Number], default: '400px' },
  /**
   * 初始宽高：设置时优先于 width / maxHeight（单位 px）
   *
   * @since 1.0.0
   */
  initWidth: { type: Number },
  /**
   * 初始化高度。
   *
   * @since 1.0.0
   */
  initHeight: { type: Number },
  /**
   * 拖拽时的最小宽度、最小内容高度（px）
   *
   * @since 1.0.0
   */
  minResizeWidth: { type: Number, default: 300 },
  /**
   * 调整大小时允许的最小高度。
   *
   * @since 1.0.0
   */
  minResizeHeight: { type: Number, default: 100 }
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue'])

const { getPrefixCls, variables } = useDesign()
const prefixCls = getPrefixCls('resize-dialog')

// 每个实例独立的标记类名：Dialog 内容通过 Teleport 渲染到 body，按该类名定位自己的 .el-dialog
const ownerClass = `${prefixCls}--${useId()}`

/**
 * 转换为尺寸。
 *
 * @param value - 当前取值
 * @returns 转换后的值
 * @since 1.0.0
 */
const toSize = (value: string | number) => (isNumber(value) ? `${value}px` : value)

const currentWidth = ref<string | number>(props.initWidth ?? props.width)
const currentHeight = ref<string>(toSize(props.initHeight ?? props.maxHeight))

watch(
  () => [props.initWidth, props.width],
  () => {
    currentWidth.value = props.initWidth ?? props.width
  }
)
watch(
  () => [props.initHeight, props.maxHeight],
  () => {
    currentHeight.value = toSize(props.initHeight ?? props.maxHeight)
  }
)

const { attach, detach } = useResize({
  /**
   * 计算允许的最小宽度。
   *
   * @returns 计算允许的最小宽度的结果
   * @since 1.0.0
   */
  minWidth: () => props.minResizeWidth,
  /**
   * 计算允许的最小高度。
   *
   * @returns 计算允许的最小高度的结果
   * @since 1.0.0
   */
  minHeight: () => props.minResizeHeight,
  /**
   * 响应宽度变更。
   *
   * @param width - 显示宽度
   * @since 1.0.0
   */
  onWidthChange: (width) => {
    currentWidth.value = `${width}px`
  },
  /**
   * 响应高度变更。
   *
   * @param height - 显示高度
   * @since 1.0.0
   */
  onHeightChange: (height) => {
    currentHeight.value = `${height}px`
  }
})

/**
 * 定位本实例的 .el-dialog：标记类名通常落在 .el-dialog 上，兼容落在其外层或内层的结构。
 *
 * @returns 定位本实例的 .el-dialog：标记类名通常落在 .el-dialog 上，兼容落在其外层或内层的结构
 * @since 1.0.0
 */
const getDialogEl = () => {
  const owner = document.querySelector<HTMLElement>(`.${ownerClass}`)
  if (!owner) return null
  const dialogCls = `${variables.elNamespace}-dialog`
  if (owner.classList.contains(dialogCls)) return owner
  return (
    owner.querySelector<HTMLElement>(`.${dialogCls}`) ?? owner.closest<HTMLElement>(`.${dialogCls}`)
  )
}

let isUnmounted = false

/**
 * 绑定拖拽监听；重复打开时 attach 内部会先清理上一次的监听。
 *
 * @since 1.0.0
 */
const handleOpened = () => {
  if (isUnmounted || !props.modelValue) return
  const dialogEl = getDialogEl()
  if (dialogEl) attach(dialogEl)
}

/**
 * 处理更新。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
const handleUpdate = (value: boolean) => {
  emit('update:modelValue', value)
}

// 打开时尽早绑定（打开动画结束的 opened 事件会再次确认）；关闭、卸载时立即清理监听
watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) {
      detach()
      return
    }
    await nextTick()
    handleOpened()
  },
  { immediate: true }
)
onBeforeUnmount(() => {
  isUnmounted = true
  detach()
})
</script>

<template>
  <Dialog
    v-bind="$attrs"
    :class="ownerClass"
    :model-value="modelValue"
    :width="currentWidth"
    :max-height="currentHeight"
    scroll
    @update:model-value="handleUpdate"
    @opened="handleOpened"
    @closed="detach"
  >
    <template v-for="(_, name) in $slots" #[name]="slotProps">
      <slot :name="name" v-bind="slotProps || {}"></slot>
    </template>
  </Dialog>
</template>
