/**
 * 注册 Activiti 的流程模型扩展。
 *
 * @see https://github.com/igdianov/activiti-bpmn-moddle
 * @author HuWillis
 * @since 1.0.0
 */

import activitiExtension from './activitiExtension'

export default {
  __init__: ['ActivitiModdleExtension'],
  ActivitiModdleExtension: ['type', activitiExtension]
}
