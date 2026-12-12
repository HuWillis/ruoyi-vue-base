<script lang="ts" setup>
import { PropType } from 'vue'

import { useDesign } from '@/hooks/web/useDesign'
import type { RouteLocationNormalizedLoaded } from 'vue-router'
import type { ContextMenuSchema } from './types'
import type { ElDropdown } from 'element-plus'

defineOptions({ name: 'ContextMenu' })

const { getPrefixCls } = useDesign()

const prefixCls = getPrefixCls('context-menu')

const { t } = useI18n()

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['visibleChange'])

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 字段结构配置。
   *
   * @since 1.0.0
   */
  schema: {
    type: Array as PropType<ContextMenuSchema[]>,
    /**
     * 为 schema 提供未传入属性时的默认值。
     *
     * @returns 独立的空数组
     * @since 1.0.0
     */
    default: () => []
  },
  /**
   * 触发器。
   *
   * @since 1.0.0
   */
  trigger: {
    type: String as PropType<'click' | 'hover' | 'contextmenu'>,
    default: 'contextmenu'
  },
  /**
   * 标签页内容。
   *
   * @since 1.0.0
   */
  tagItem: {
    type: Object as PropType<RouteLocationNormalizedLoaded>,
    /**
     * 为 tagItem 提供未传入属性时的默认值。
     *
     * @returns 独立的空对象
     * @since 1.0.0
     */
    default: () => ({})
  }
})

/**
 * 按命令标识分派交互操作。
 *
 * @param item - 当前数据项
 * @since 1.0.0
 */
const command = (item: ContextMenuSchema) => {
  item.command && item.command(item)
}

/**
 * 向父组件发送 visibleChange 事件。
 *
 * @param visible - 是否可见
 * @since 1.0.0
 */
const visibleChange = (visible: boolean) => {
  emit('visibleChange', visible, props.tagItem)
}

const elDropdownMenuRef = ref<ComponentRef<typeof ElDropdown>>()

defineExpose({
  elDropdownMenuRef,
  tagItem: props.tagItem
})
</script>

<template>
  <ElDropdown
    ref="elDropdownMenuRef"
    :class="prefixCls"
    :trigger="trigger"
    placement="bottom-start"
    popper-class="v-context-menu-popper"
    @command="command"
    @visible-change="visibleChange"
  >
    <slot></slot>
    <template #dropdown>
      <ElDropdownMenu>
        <ElDropdownItem
          v-for="(item, index) in schema"
          :key="`${item.label}-${index}`"
          :command="item"
          :disabled="item.disabled"
          :divided="item.divided"
        >
          <Icon :icon="item.icon" />
          {{ t(item.label) }}
        </ElDropdownItem>
      </ElDropdownMenu>
    </template>
  </ElDropdown>
</template>
