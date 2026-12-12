'use strict'

import { some } from 'min-dash'

const ALLOWED_TYPES = {
  FailedJobRetryTimeCycle: [
    'bpmn:StartEvent',
    'bpmn:BoundaryEvent',
    'bpmn:IntermediateCatchEvent',
    'bpmn:Activity'
  ],
  Connector: ['bpmn:EndEvent', 'bpmn:IntermediateThrowEvent'],
  Field: ['bpmn:EndEvent', 'bpmn:IntermediateThrowEvent']
}

/**
 * 判断输入是否属于指定类型。
 *
 * @param element - 目标元素
 * @param type - 类型标识
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
function is(element, type) {
  return element && typeof element.$instanceOf === 'function' && element.$instanceOf(type)
}

/**
 * 检查目标类型是否存在。
 *
 * @param element - 目标元素
 * @returns 检查目标类型是否存在的结果
 * @since 1.0.0
 */
function exists(element) {
  return element && element.length
}

/**
 * 判断集合中是否包含目标类型。
 *
 * @param collection - 待处理集合
 * @param type - 类型标识
 * @returns 判断集合中是否包含目标类型的结果
 * @since 1.0.0
 */
function includesType(collection, type) {
  return (
    exists(collection) &&
    some(collection, function (element) {
      return is(element, type)
    })
  )
}

/**
 * 判断是否匹配任一指定类型。
 *
 * @param element - 目标元素
 * @param types - 类型
 * @returns 判断是否匹配任一指定类型的结果
 * @since 1.0.0
 */
function anyType(element, types) {
  return some(types, function (type) {
    return is(element, type)
  })
}

/**
 * 判断是否符合 Allowed 条件。
 *
 * @param propName - 属性名称
 * @param propDescriptor - 属性描述信息
 * @param newElement - 新元素
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
function isAllowed(propName, propDescriptor, newElement) {
  const name = propDescriptor.name,
    types = ALLOWED_TYPES[name.replace(/activiti:/, '')]

  return name === propName && anyType(newElement, types)
}

/**
 * 装配Activiti流程扩展。
 *
 * @param eventBus - 事件总线
 * @since 1.0.0
 */
function ActivitiModdleExtension(eventBus) {
  eventBus.on(
    'property.clone',
    function (context) {
      const newElement = context.newElement,
        propDescriptor = context.propertyDescriptor

      this.canCloneProperty(newElement, propDescriptor)
    },
    this
  )
}

ActivitiModdleExtension.$inject = ['eventBus']

ActivitiModdleExtension.prototype.canCloneProperty = function (newElement, propDescriptor) {
  if (isAllowed('activiti:FailedJobRetryTimeCycle', propDescriptor, newElement)) {
    return (
      includesType(newElement.eventDefinitions, 'bpmn:TimerEventDefinition') ||
      includesType(newElement.eventDefinitions, 'bpmn:SignalEventDefinition') ||
      is(newElement.loopCharacteristics, 'bpmn:MultiInstanceLoopCharacteristics')
    )
  }

  if (isAllowed('activiti:Connector', propDescriptor, newElement)) {
    return includesType(newElement.eventDefinitions, 'bpmn:MessageEventDefinition')
  }

  if (isAllowed('activiti:Field', propDescriptor, newElement)) {
    return includesType(newElement.eventDefinitions, 'bpmn:MessageEventDefinition')
  }
}

// module.exports = ActivitiModdleExtension;
export default ActivitiModdleExtension
