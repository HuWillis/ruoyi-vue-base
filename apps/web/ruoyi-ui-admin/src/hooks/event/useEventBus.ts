import { getCurrentScope, onScopeDispose } from 'vue'
import { useEmitt } from '@/hooks/web/useEmitt'

/**
 * 选择器的选项数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface Option {
  /**
   * 事件名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 回调。
   *
   * @since 1.0.0
   */
  callback: Fn
}

/**
 * 事件总线（与上游 useEventBus 写法一致）
 * 与 useEmitt 共用同一个 mitt 实例，两种写法注册/触发的事件互通
 *
 * @param option - 当前选项
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useEventBus = (option?: Option) => {
  const { emitter } = useEmitt()

  if (option) {
    emitter.on(option.name, option.callback)

    // 组件卸载或 effectScope 停止时只移除本次注册的回调，不影响其他组件对同名事件的监听
    if (getCurrentScope()) {
      onScopeDispose(() => {
        emitter.off(option.name, option.callback)
      })
    }
  }

  return {
    on: emitter.on,
    off: emitter.off,
    emit: emitter.emit,
    all: emitter.all
  }
}
