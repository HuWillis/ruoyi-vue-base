import BpmnRules from 'bpmn-js/lib/features/rules/BpmnRules'
import inherits from 'inherits'

/**
 * 注册流程建模的交互规则。
 *
 * @param eventBus - 事件总线
 * @since 1.0.0
 */
export default function CustomRules(eventBus) {
  BpmnRules.call(this, eventBus)
}

inherits(CustomRules, BpmnRules)

CustomRules.prototype.canDrop = function () {
  return false
}

CustomRules.prototype.canMove = function () {
  return false
}
