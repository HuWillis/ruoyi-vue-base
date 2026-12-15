import mitt from 'mitt'
import { getCurrentScope, onScopeDispose } from 'vue'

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

const emitter = mitt()

/**
 * 提供 Emitt 的状态与操作。
 *
 * @param option - 当前选项
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useEmitt = (option?: Option) => {
  if (option) {
    emitter.on(option.name, option.callback)

    // 组件卸载或 effectScope 停止时只移除本次注册的回调，不影响其他监听（含 useEventBus）
    if (getCurrentScope()) {
      onScopeDispose(() => {
        emitter.off(option.name, option.callback)
      })
    }
  }

  return {
    emitter
  }
}
