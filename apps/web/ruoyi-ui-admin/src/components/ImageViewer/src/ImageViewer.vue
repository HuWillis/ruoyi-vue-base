<script lang="ts" setup>
import { PropType } from 'vue'

defineOptions({ name: 'ImageViewer' })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 地址列表。
   *
   * @since 1.0.0
   */
  urlList: {
    type: Array as PropType<string[]>,
    /**
     * 为 urlList 提供未传入属性时的默认值。
     *
     * @returns 独立的空数组
     * @since 1.0.0
     */
    default: (): string[] => []
  },
  /**
   * 界面层叠顺序。
   *
   * @since 1.0.0
   */
  zIndex: { type: Number, default: 200 },
  /**
   * 初始展示项的索引。
   *
   * @since 1.0.0
   */
  initialIndex: { type: Number, default: 0 },
  /**
   * 是否允许循环切换。
   *
   * @since 1.0.0
   */
  infinite: { type: Boolean, default: true },
  /**
   * 点击遮罩时是否关闭。
   *
   * @since 1.0.0
   */
  hideOnClickModal: { type: Boolean, default: false },
  /**
   * 是否将浮层挂载到外部容器。
   *
   * @since 1.0.0
   */
  teleported: { type: Boolean, default: false },
  /**
   * 是否显示。
   *
   * @since 1.0.0
   */
  show: { type: Boolean, default: false }
})

const getBindValue = computed(() => {
  const propsData: Recordable = { ...props }
  delete propsData.show
  return propsData
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{ (e: 'close'): void }>()

const show = ref(props.show)

/**
 * 关闭当前面板。
 *
 * @since 1.0.0
 */
const close = () => {
  show.value = false
  emit('close')
}
</script>

<template>
  <ElImageViewer v-if="show" v-bind="getBindValue" @close="close" />
</template>
