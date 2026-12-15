/**
 * 获取当前流程设计器的建模实例和服务。
 *
 * @returns 当前流程设计器的实例集合
 * @since 1.0.0
 */
const bpmnInstances = () => (window as any)?.bpmnInstances
/**
 * 创建监听器实例。
 *
 * @param options - 可选项列表
 * @param isTask - is任务
 * @param prefix - 前缀
 * @returns 创建的监听器实例
 * @since 1.0.0
 */
export function createListenerObject(options, isTask, prefix) {
  const listenerObj = Object.create(null)
  listenerObj.event = options.event
  isTask && (listenerObj.id = options.id) // 任务监听器特有的 id 字段
  switch (options.listenerType) {
    case 'scriptListener':
      listenerObj.script = createScriptObject(options, prefix)
      break
    case 'expressionListener':
      listenerObj.expression = options.expression
      break
    case 'delegateExpressionListener':
      listenerObj.delegateExpression = options.delegateExpression
      break
    default:
      listenerObj.class = options.class
  }
  // 注入字段
  if (options.fields) {
    listenerObj.fields = options.fields.map((field) => {
      return createFieldObject(field, prefix)
    })
  }
  // 任务监听器的 定时器 设置
  if (isTask && options.event === 'timeout' && !!options.eventDefinitionType) {
    const timeDefinition = bpmnInstances().moddle.create('bpmn:FormalExpression', {
      body: options.eventTimeDefinitions
    })
    const TimerEventDefinition = bpmnInstances().moddle.create('bpmn:TimerEventDefinition', {
      id: `TimerEventDefinition_${uuid(8)}`,
      [`time${options.eventDefinitionType.replace(/^\S/, (s) => s.toUpperCase())}`]: timeDefinition
    })
    listenerObj.eventDefinitions = [TimerEventDefinition]
  }
  return bpmnInstances().moddle.create(
    `${prefix}:${isTask ? 'TaskListener' : 'ExecutionListener'}`,
    listenerObj
  )
}

/**
 * 创建 监听器的注入字段 实例。
 *
 * @param option - 当前选项
 * @param prefix - 前缀
 * @returns 创建的 监听器的注入字段 实例
 * @since 1.0.0
 */
export function createFieldObject(option, prefix) {
  const { name, fieldType, string, expression } = option
  const fieldConfig = fieldType === 'string' ? { name, string } : { name, expression }
  return bpmnInstances().moddle.create(`${prefix}:Field`, fieldConfig)
}

/**
 * 创建脚本实例。
 *
 * @param options - 可选项列表
 * @param prefix - 前缀
 * @returns 创建的脚本实例
 * @since 1.0.0
 */
export function createScriptObject(options, prefix) {
  const { scriptType, scriptFormat, value, resource } = options
  const scriptConfig =
    scriptType === 'inlineScript' ? { scriptFormat, value } : { scriptFormat, resource }
  return bpmnInstances().moddle.create(`${prefix}:Script`, scriptConfig)
}

/**
 * 将扩展属性写回当前流程元素。
 *
 * @param element - 目标元素
 * @param extensionList - 扩展列表
 * @since 1.0.0
 */
export function updateElementExtensions(element, extensionList) {
  const extensions = bpmnInstances().moddle.create('bpmn:ExtensionElements', {
    values: extensionList
  })
  // 直接使用原始元素对象，不需要toRaw包装
  bpmnInstances().modeling.updateProperties(element, {
    extensionElements: extensions
  })
}

/**
 * 生成唯一标识。
 *
 * @param length - 长度
 * @param chars - 待处理的字符集合
 * @returns 处理结果
 * @since 1.0.0
 */
export function uuid(length = 8, chars?) {
  let result = ''
  const charsString = chars || '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
  for (let i = length; i > 0; --i) {
    result += charsString[Math.floor(Math.random() * charsString.length)]
  }
  return result
}
