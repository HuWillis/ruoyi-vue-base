//outside.js

const ctx = '@@clickoutsideContext'

export default {
  /**
   * 绑定事件监听器。
   *
   * @param el - 目标页面元素
   * @param binding - 指令的绑定值与修饰符
   * @param vnode - 虚拟节点
   * @since 1.0.0
   */
  bind(el, binding, vnode) {
    const ele = el
    const documentHandler = (e) => {
      if (!vnode.context || ele.contains(e.target)) {
        return false
      }
      // 调用指令回调
      if (binding.expression) {
        vnode.context[el[ctx].methodName](e)
      } else {
        el[ctx].bindingFn(e)
      }
    }
    // 将方法添加到ele
    ele[ctx] = {
      documentHandler,
      methodName: binding.expression,
      bindingFn: binding.value
    }

    setTimeout(() => {
      document.addEventListener('touchstart', documentHandler) // 为document绑定事件
    })
  },
  /**
   * 更新指定记录。
   *
   * @param el - 目标页面元素
   * @param binding - 指令的绑定值与修饰符
   * @since 1.0.0
   */
  update(el, binding) {
    const ele = el
    ele[ctx].methodName = binding.expression
    ele[ctx].bindingFn = binding.value
  },
  /**
   * 移除已绑定的事件监听器。
   *
   * @param el - 目标页面元素
   * @since 1.0.0
   */
  unbind(el) {
    document.removeEventListener('touchstart', el[ctx].documentHandler) // 解绑
    delete el[ctx]
  }
}
