<template>
  <el-card v-loading="loading" class="box-card">
    <MyProcessViewer key="designer" :xml="view.bpmnXml || ''" :view="view" class="process-viewer" />
  </el-card>
</template>
<script lang="ts" setup>
import { onMounted } from 'vue'
import { propTypes } from '@/utils/propTypes'
import { MyProcessViewer } from '@/components/bpmnProcessDesigner/package'

defineOptions({ name: 'BpmProcessInstanceBpmnViewer' })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 是否加载中。
   *
   * @since 1.0.0
   */
  loading: propTypes.bool.def(false),
  /**
   * BPMN流程定义文本。
   *
   * @since 1.0.0
   */
  bpmnXml: propTypes.string.def(''),
  /**
   * 模型视图。
   *
   * @since 1.0.0
   */
  modelView: propTypes.object
})

/**
 * BPMN 流程图数据。
 *
 * @since 1.0.0
 */
const view = ref({
  bpmnXml: ''
})

/** 只有 loading 完成时，才去加载流程列表 */
watch(
  () => props.modelView,
  async (newModelView) => {
    // 加载最新
    if (newModelView) {
      //@ts-ignore
      view.value = {
        ...newModelView,
        bpmnXml: newModelView.bpmnXml || ''
      }
    }
  }
)

/** 监听 bpmnXml */
watch(
  () => props.bpmnXml,
  (value) => {
    view.value.bpmnXml = value || ''
  }
)

/**
 * 初始同步 props 到 view。
 *
 * @since 1.0.0
 */
const syncView = () => {
  if (props.modelView) {
    //@ts-ignore
    view.value = props.modelView
  }
  if (props.bpmnXml) {
    view.value.bpmnXml = props.bpmnXml
  }
}

/** mounted：初始同步 */
onMounted(() => {
  syncView()
})
</script>
<style lang="scss" scoped>
.box-card {
  display: flex;
  width: 100%;
  height: 100%;
  margin-bottom: 0;
  flex-direction: column;

  :deep(.el-card__body) {
    display: flex;
    min-height: 0;
    padding: 0;
    flex: 1;
    flex-direction: column;
  }

  :deep(.process-viewer) {
    width: 100%;
    flex: 1;
    min-height: 0;
    overflow: auto;
  }
}
</style>
