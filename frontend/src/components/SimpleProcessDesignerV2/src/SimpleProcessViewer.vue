<template>
  <SimpleProcessModel :flow-node="simpleModel" :readonly="true" />
</template>

<script setup lang="ts">
import { useWatchNode } from './node'
import { SimpleFlowNode } from './consts'

defineOptions({
  name: 'SimpleProcessViewer'
})

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 当前编辑的流程节点。
   *
   * @since 1.0.0
   */
  flowNode: {
    type: Object as () => SimpleFlowNode,
    required: true
  },
  /**
   * 流程任务。
   *
   * @since 1.0.0
   */
  tasks: {
    type: Array,
    /**
     * 为 tasks 提供未传入属性时的默认值。
     *
     * @returns 独立的空数组
     * @since 1.0.0
     */
    default: () => [] as any[]
  },
  /**
   * 流程实例。
   *
   * @since 1.0.0
   */
  processInstance: {
    type: Object,
    /**
     * 为 processInstance 提供未传入属性时的默认值。
     *
     * @returns 未指定 processInstance 时使用的值
     * @since 1.0.0
     */
    default: () => undefined
  }
})
const approveTasks = ref<any[]>(props.tasks)
const currentProcessInstance = ref(props.processInstance)
const simpleModel = useWatchNode(props)
watch(
  () => props.tasks,
  (newValue) => {
    approveTasks.value = newValue
  }
)
watch(
  () => props.processInstance,
  (newValue) => {
    currentProcessInstance.value = newValue
  }
)

provide('tasks', approveTasks)
provide('processInstance', currentProcessInstance)
</script>
