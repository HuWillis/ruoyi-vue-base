<template>
  <div class="my-process-palette">
    <div class="test-button" @click="addTask" @mousedown="addTask">测试任务</div>
    <div class="test-container" id="palette-container">1</div>
  </div>
</template>

<script lang="ts" setup>
import { assign } from 'min-dash'

defineOptions({ name: 'MyProcessPalette' })

/**
 * 获取当前流程设计器的建模实例和服务。
 *
 * @returns 当前流程设计器的实例集合
 * @since 1.0.0
 */
const bpmnInstances = () => (window as any).bpmnInstances
/**
 * 添加任务信息。
 *
 * @param event - 触发操作的事件
 * @param options - 可选项列表
 * @since 1.0.0
 */
const addTask = (event, options: any = {}) => {
  const ElementFactory = bpmnInstances().elementFactory
  const create = bpmnInstances().modeler.get('create')

  console.log(ElementFactory, create)

  const shape = ElementFactory.createShape(assign({ type: 'bpmn:UserTask' }, options))

  if (options) {
    shape.businessObject.di.isExpanded = options.isExpanded
  }

  console.log(event, 'event')
  console.log(shape, 'shape')
  create.start(event, shape)
}
</script>

<style scoped lang="scss">
.my-process-palette {
  padding: 80px 20px 20px;
  box-sizing: border-box;

  .test-button {
    padding: 8px 16px;
    cursor: pointer;
    border: 1px solid rgb(24 144 255 / 80%);
    border-radius: 4px;
    box-sizing: border-box;
  }
}
</style>
