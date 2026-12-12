import UserTask from './task-components/UserTask.vue'
import ServiceTask from './task-components/ServiceTask.vue'
import ScriptTask from './task-components/ScriptTask.vue'
import ReceiveTask from './task-components/ReceiveTask.vue'
import CallActivity from './task-components/CallActivity.vue'

export const installedComponent = {
  UserTask: {
    name: '用户任务',
    component: UserTask
  },
  ServiceTask: {
    name: '服务任务',
    component: ServiceTask
  },
  ScriptTask: {
    name: '脚本任务',
    component: ScriptTask
  },
  ReceiveTask: {
    name: '接收任务',
    component: ReceiveTask
  },
  CallActivity: {
    name: '调用活动',
    component: CallActivity
  }
}

/**
 * 获取任务折叠项名称。
 *
 * @param elementType - 元素类型
 * @returns 任务折叠项名称
 * @since 1.0.0
 */
export const getTaskCollapseItemName = (elementType) => {
  return installedComponent[elementType].name
}

/**
 * 判断是否符合 TaskCollapseItemShow 条件。
 *
 * @param elementType - 元素类型
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isTaskCollapseItemShow = (elementType) => {
  return installedComponent[elementType]
}
