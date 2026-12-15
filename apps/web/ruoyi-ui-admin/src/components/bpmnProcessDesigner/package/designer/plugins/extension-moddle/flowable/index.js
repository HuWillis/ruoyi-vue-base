/**
 * 注册 Flowable 的流程模型扩展。
 *
 * @see https://github.com/igdianov/activiti-bpmn-moddle
 * @author HuWillis
 * @since 1.0.0
 */
import flowableExtension from './flowableExtension'

export default {
  __init__: ['FlowableModdleExtension'],
  FlowableModdleExtension: ['type', flowableExtension]
}
