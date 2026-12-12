<template>
  <div class="panel-tab__content">
    <component :is="customConfigComponent" v-bind="$props" />
  </div>
</template>

<script lang="ts" setup>
import { CustomConfigMap } from './data'

defineOptions({ name: 'ElementCustomConfig' })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: String,
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: String,
  /**
   * 流程元素对应的业务对象。
   *
   * @since 1.0.0
   */
  businessObject: {
    type: Object,
    /**
     * 为 businessObject 提供未传入属性时的默认值。
     *
     * @since 1.0.0
     */
    default: () => {}
  }
})

const customConfigComponent = ref<any>(null)

watch(
  () => props.businessObject,
  () => {
    if (props.type && props.businessObject) {
      let val = props.type
      if (props.businessObject.eventDefinitions) {
        val += props.businessObject.eventDefinitions[0]?.$type.split(':')[1] || ''
      }
      customConfigComponent.value = CustomConfigMap[val]?.componet
    }
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped></style>
