import BpmnRenderer from 'bpmn-js/lib/draw/BpmnRenderer'

/**
 * 初始化自定义流程节点渲染器。
 *
 * @param config - 配置选项
 * @param eventBus - 事件总线
 * @param styles - 样式设置
 * @param pathMap - 路径映射表
 * @param canvas - 当前画布
 * @param textRenderer - 节点文本渲染器
 * @since 1.0.0
 */
export default function CustomRenderer(config, eventBus, styles, pathMap, canvas, textRenderer) {
  BpmnRenderer.call(this, config, eventBus, styles, pathMap, canvas, textRenderer, 2000)

  this.handlers['label'] = function () {
    return null
  }
}

/**
 * 核心，利用空对象作为中介；。
 *
 * @since 1.0.0
 */
const F = function () {} // 核心，利用空对象作为中介；
F.prototype = BpmnRenderer.prototype // 核心，将父类的原型赋值给空对象F；
CustomRenderer.prototype = new F() // 核心，将 F的实例赋值给子类；
CustomRenderer.prototype.constructor = CustomRenderer // 修复子类CustomRenderer的构造器指向，防止原型链的混乱；
