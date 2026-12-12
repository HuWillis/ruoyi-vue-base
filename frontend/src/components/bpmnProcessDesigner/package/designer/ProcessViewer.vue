<template>
  <div class="process-viewer">
    <div style="height: 100%" ref="processCanvas"> </div>
    <!-- 自定义箭头样式，用于已完成状态下流程连线箭头 -->
    <defs ref="customDefs">
      <marker
        id="sequenceflow-end-white-success"
        viewBox="0 0 20 20"
        refX="11"
        refY="10"
        markerWidth="10"
        markerHeight="10"
        orient="auto"
      >
        <path
          class="success-arrow"
          d="M 1 5 L 11 10 L 1 15 Z"
          style="stroke-width: 1px; stroke-linecap: round; stroke-dasharray: 10000, 1"
        />
      </marker>
      <marker
        id="conditional-flow-marker-white-success"
        viewBox="0 0 20 20"
        refX="-1"
        refY="10"
        markerWidth="10"
        markerHeight="10"
        orient="auto"
      >
        <path
          class="success-conditional"
          d="M 0 10 L 8 6 L 16 10 L 8 14 Z"
          style="stroke-width: 1px; stroke-linecap: round; stroke-dasharray: 10000, 1"
        />
      </marker>
    </defs>

    <!-- 审批记录 -->
    <el-dialog :title="dialogTitle || '审批记录'" v-model="dialogVisible" width="1000px">
      <el-row>
        <el-table
          :data="selectTasks"
          size="small"
          border
          header-cell-class-name="table-header-gray"
        >
          <el-table-column
            label="序号"
            header-align="center"
            align="center"
            type="index"
            width="50"
          />
          <el-table-column
            label="审批人"
            min-width="100"
            align="center"
            v-if="selectActivityType === 'bpmn:UserTask'"
          >
            <template #default="scope">
              {{ scope.row.assigneeUser?.nickname || scope.row.ownerUser?.nickname }}
            </template>
          </el-table-column>
          <el-table-column
            label="发起人"
            prop="assigneeUser.nickname"
            min-width="100"
            align="center"
            v-else
          />
          <el-table-column label="部门" min-width="100" align="center">
            <template #default="scope">
              {{ scope.row.assigneeUser?.deptName || scope.row.ownerUser?.deptName }}
            </template>
          </el-table-column>
          <el-table-column
            :formatter="dateFormatter"
            align="center"
            label="开始时间"
            prop="createTime"
            min-width="140"
          />
          <el-table-column
            :formatter="dateFormatter"
            align="center"
            label="结束时间"
            prop="endTime"
            min-width="140"
          />
          <el-table-column align="center" label="审批状态" prop="status" min-width="90">
            <template #default="scope">
              <dict-tag :type="DICT_TYPE.BPM_TASK_STATUS" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            label="审批建议"
            prop="reason"
            min-width="120"
            v-if="selectActivityType === 'bpmn:UserTask'"
          />
          <el-table-column align="center" label="耗时" prop="durationInMillis" width="100">
            <template #default="scope">
              {{ formatPast2(scope.row.durationInMillis) }}
            </template>
          </el-table-column>
        </el-table>
      </el-row>
    </el-dialog>

    <!-- Zoom：放大、缩小 -->
    <div style="position: absolute; top: 0; left: 0; width: 100%">
      <el-row type="flex" justify="end">
        <el-button-group key="scale-control" size="default">
          <el-button
            size="default"
            :plain="true"
            :disabled="defaultZoom <= 0.3"
            :icon="ZoomOut"
            @click="processZoomOut()"
          />
          <el-button size="default" style="width: 90px">
            {{ Math.floor(defaultZoom * 10 * 10) + '%' }}
          </el-button>
          <el-button
            size="default"
            :plain="true"
            :disabled="defaultZoom >= 3.9"
            :icon="ZoomIn"
            @click="processZoomIn()"
          />
          <el-button size="default" :icon="ScaleToOriginal" @click="processReZoom()" />
        </el-button-group>
      </el-row>
    </div>
  </div>
</template>

<script lang="ts" setup>
import '../theme/index.scss'
import BpmnViewer from 'bpmn-js/lib/Viewer'
import MoveCanvasModule from 'diagram-js/lib/navigation/movecanvas'
import type Canvas from 'diagram-js/lib/core/Canvas'
import type ElementRegistry from 'diagram-js/lib/core/ElementRegistry'
import { ZoomOut, ZoomIn, ScaleToOriginal } from '@element-plus/icons-vue'
import { DICT_TYPE } from '@/utils/dict'
import { dateFormatter, formatPast2 } from '@/utils/formatTime'
import { BpmProcessInstanceStatus } from '@/utils/constants'

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 流程定义的XML文本。
   *
   * @since 1.0.0
   */
  xml: {
    type: String,
    required: true
  },
  /**
   * 目标视图。
   *
   * @since 1.0.0
   */
  view: {
    type: Object,
    require: true
  }
})

const processCanvas = ref()
const bpmnViewer = ref<BpmnViewer | null>(null)
const customDefs = ref()
/**
 * 默认缩放比例。
 *
 * @since 1.0.0
 */
const defaultZoom = ref(1)
/**
 * 是否加载中。
 *
 * @since 1.0.0
 */
const isLoading = ref(false)

/**
 * 流程实例。
 *
 * @since 1.0.0
 */
const processInstance = ref<any>({})
/**
 * 流程任务。
 *
 * @since 1.0.0
 */
const tasks = ref([])

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 对话框标题。
 *
 * @since 1.0.0
 */
const dialogTitle = ref<string | undefined>(undefined)
/**
 * 选中 Task 的活动编号。
 *
 * @since 1.0.0
 */
const selectActivityType = ref<string | undefined>(undefined)
/**
 * 选中的任务数组。
 *
 * @since 1.0.0
 */
const selectTasks = ref<any[]>([])

/**
 * BpmnCanvas 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type BpmnCanvas = Omit<Canvas, 'zoom'> & {
  /**
   * 流程图的SVG容器。
   *
   * @since 1.0.0
   */
  _svg?: SVGSVGElement
  /**
   * 供调用方处理 zoom 事件的回调。
   *
   * @since 1.0.0
   */
  zoom: (
    newScale?: number | 'fit-viewport',
    center?:
      | 'auto'
      | {
          /**
           * 横向坐标。
           *
           * @since 1.0.0
           */
          x: number
          /**
           * 纵向坐标。
           *
           * @since 1.0.0
           */
          y: number
        }
  ) => number
}

/**
 * 读取 Canvas 信息。
 *
 * @returns  Canvas 信息
 * @since 1.0.0
 */
const getCanvas = () => bpmnViewer.value?.get<BpmnCanvas>('canvas')
/**
 * 读取 ElementRegistry 信息。
 *
 * @returns  ElementRegistry 信息
 * @since 1.0.0
 */
const getElementRegistry = () => bpmnViewer.value?.get<ElementRegistry>('elementRegistry')

/**
 * 恢复流程画布的缩放比例。
 *
 * @since 1.0.0
 */
const processReZoom = () => {
  defaultZoom.value = 1
  getCanvas()?.zoom('fit-viewport', 'auto')
}

let resizeObserver: ResizeObserver | null = null

/**
 * 停止 ResizeObserver。
 *
 * @since 1.0.0
 */
const stopResizeObserver = () => {
  if (resizeObserver) {
    resizeObserver.disconnect()
    resizeObserver = null
  }
}

/**
 * 启动 ResizeObserver 监听容器尺寸变化。
 *
 * @since 1.0.0
 */
const startResizeObserver = () => {
  stopResizeObserver()
  if (!processCanvas.value || !bpmnViewer.value) {
    return
  }

  const { clientWidth, clientHeight } = processCanvas.value
  if (clientWidth > 0 && clientHeight > 0) {
    processReZoom()
    return
  }

  resizeObserver = new ResizeObserver((entries) => {
    for (const entry of entries) {
      const { width, height } = entry.contentRect
      if (width > 0 && height > 0 && bpmnViewer.value) {
        processReZoom()
        stopResizeObserver()
      }
    }
  })
  resizeObserver.observe(processCanvas.value)
}

/**
 * 放大流程图。
 *
 * @param zoomStep - 单次缩放的步长
 * @since 1.0.0
 */
const processZoomIn = (zoomStep = 0.1) => {
  let newZoom = Math.floor(defaultZoom.value * 100 + zoomStep * 100) / 100
  if (newZoom > 4) {
    throw new Error('[Process Designer Warn ]: The zoom ratio cannot be greater than 4')
  }
  defaultZoom.value = newZoom
  getCanvas()?.zoom(defaultZoom.value)
}

/**
 * 缩小流程图。
 *
 * @param zoomStep - 单次缩放的步长
 * @since 1.0.0
 */
const processZoomOut = (zoomStep = 0.1) => {
  let newZoom = Math.floor(defaultZoom.value * 100 - zoomStep * 100) / 100
  if (newZoom < 0.2) {
    throw new Error('[Process Designer Warn ]: The zoom ratio cannot be less than 0.2')
  }
  defaultZoom.value = newZoom
  getCanvas()?.zoom(defaultZoom.value)
}

/**
 * 流程图预览清空。
 *
 * @since 1.0.0
 */
const clearViewer = () => {
  stopResizeObserver()
  if (processCanvas.value) {
    processCanvas.value.innerHTML = ''
  }
  if (bpmnViewer.value) {
    bpmnViewer.value.destroy()
  }
  bpmnViewer.value = null
}

/** 添加自定义箭头 */
/**
 * 注册流程图使用的自定义图形定义。
 *
 * @since 1.0.0
 */
const addCustomDefs = () => {
  if (!bpmnViewer.value) {
    return
  }
  const canvas = getCanvas()
  const svg = canvas?._svg
  svg?.appendChild(customDefs.value)
}

/**
 * 节点选中。
 *
 * @param element - 目标元素
 * @since 1.0.0
 */
const onSelectElement = (element: any) => {
  // 清空原选中
  selectActivityType.value = undefined
  dialogTitle.value = undefined
  if (!element || !processInstance.value?.id) {
    return
  }

  // UserTask 的情况
  const activityType = element.type
  selectActivityType.value = activityType
  if (activityType === 'bpmn:UserTask') {
    dialogTitle.value = element.businessObject ? element.businessObject.name : undefined
    selectTasks.value = tasks.value.filter((item: any) => item?.taskDefinitionKey === element.id)
    dialogVisible.value = true
  } else if (activityType === 'bpmn:EndEvent' || activityType === 'bpmn:StartEvent') {
    dialogTitle.value = '审批信息'
    selectTasks.value = [
      {
        assigneeUser: processInstance.value.startUser,
        createTime: processInstance.value.startTime,
        endTime: processInstance.value.endTime,
        status: processInstance.value.status,
        durationInMillis: processInstance.value.durationInMillis
      }
    ]
    dialogVisible.value = true
  }
}

/**
 * 初始化 BPMN 视图。
 *
 * @param xml - 流程定义的XML文本
 * @since 1.0.0
 */
const importXML = async (xml: string) => {
  // 清空流程图
  clearViewer()

  // 初始化流程图
  if (xml != null && xml !== '') {
    try {
      bpmnViewer.value = new BpmnViewer({
        additionalModules: [MoveCanvasModule],
        container: processCanvas.value
      })
      // 增加点击事件
      bpmnViewer.value.on('element.click', ({ element }) => {
        onSelectElement(element)
      })

      // 初始化 BPMN 视图
      isLoading.value = true
      await bpmnViewer.value.importXML(xml)
      // 自定义成功的箭头
      addCustomDefs()
    } catch (e) {
      clearViewer()
    } finally {
      isLoading.value = false
      // 高亮流程
      setProcessStatus(props.view)
      // 启动 ResizeObserver，等待容器可见且有尺寸时自动居中
      // 对应 https://github.com/yudaocode/yudao-ui-admin-vue3/pull/221 场景
      if (bpmnViewer.value) {
        await nextTick()
        startResizeObserver()
      }
    }
  }
}

/**
 * 高亮流程。
 *
 * @param view - 目标视图
 * @since 1.0.0
 */
const setProcessStatus = (view: any) => {
  // 设置相关变量
  if (!view || !view.processInstance) {
    return
  }
  processInstance.value = view.processInstance
  tasks.value = view.tasks
  if (isLoading.value || !bpmnViewer.value) {
    return
  }
  const {
    unfinishedTaskActivityIds,
    finishedTaskActivityIds,
    finishedSequenceFlowActivityIds,
    rejectedTaskActivityIds
  } = view
  const canvas = getCanvas()
  const elementRegistry = getElementRegistry()
  if (!canvas || !elementRegistry) {
    return
  }

  // 已完成节点
  if (Array.isArray(finishedSequenceFlowActivityIds)) {
    finishedSequenceFlowActivityIds.forEach((item: any) => {
      if (item != null) {
        canvas.addMarker(item, 'success')
        const element = elementRegistry.get(item)
        const conditionExpression = element?.businessObject.conditionExpression
        if (conditionExpression) {
          canvas.addMarker(item, 'condition-expression')
        }
      }
    })
  }
  if (Array.isArray(finishedTaskActivityIds)) {
    finishedTaskActivityIds.forEach((item: any) => canvas.addMarker(item, 'success'))
  }

  // 未完成节点
  if (Array.isArray(unfinishedTaskActivityIds)) {
    unfinishedTaskActivityIds.forEach((item: any) => canvas.addMarker(item, 'primary'))
  }

  // 被拒绝节点
  if (Array.isArray(rejectedTaskActivityIds)) {
    rejectedTaskActivityIds.forEach((item: any) => {
      if (item != null) {
        canvas.addMarker(item, 'danger')
      }
    })
  }

  // 特殊：处理 end 节点的高亮。因为 end 在拒绝、取消时，被后端计算成了 finishedTaskActivityIds 里
  if (
    [BpmProcessInstanceStatus.CANCEL, BpmProcessInstanceStatus.REJECT].includes(
      processInstance.value.status
    )
  ) {
    const endNodes = elementRegistry.filter((element: any) => element.type === 'bpmn:EndEvent')
    endNodes.forEach((item: any) => {
      canvas.removeMarker(item.id, 'success')
      if (processInstance.value.status === BpmProcessInstanceStatus.CANCEL) {
        canvas.addMarker(item.id, 'cancel')
      } else {
        canvas.addMarker(item.id, 'danger')
      }
    })
  }
}

watch(
  () => props.xml,
  (newXml) => {
    if (processCanvas.value) {
      importXML(newXml || '')
    }
  }
)

watch(
  () => props.view,
  (newView) => {
    setProcessStatus(newView)
  },
  { immediate: true }
)

/** mounted：初始化 */
onMounted(() => {
  importXML(props.xml)
  setProcessStatus(props.view)
})

/** unmount：销毁 */
onBeforeUnmount(() => {
  clearViewer()
})
</script>
