import { getCurrentScope, onScopeDispose, ref, unref } from 'vue'

/**
 * ScrollToParams 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ScrollToParams {
  /**
   * 目标页面元素。
   *
   * @since 1.0.0
   */
  el: HTMLElement
  /**
   * 目标路由。
   *
   * @since 1.0.0
   */
  to: number
  /**
   * 显示位置。
   *
   * @since 1.0.0
   */
  position: string
  /**
   * 执行时长。
   *
   * @since 1.0.0
   */
  duration?: number
  /**
   * 操作完成后的回调。
   *
   * @since 1.0.0
   */
  callback?: () => void
}

/**
 * 计算滚动动画的缓入缓出位置。
 *
 * @param t - 国际化翻译函数
 * @param b - 第二个比较值
 * @param c - 当前分量值
 * @param d - 持续时长
 * @returns 当前进度对应的滚动位置
 * @since 1.0.0
 */
const easeInOutQuad = (t: number, b: number, c: number, d: number) => {
  t /= d / 2
  if (t < 1) {
    return (c / 2) * t * t + b
  }
  t--
  return (-c / 2) * (t * (t - 2) - 1) + b
}
/**
 * 更新目标的移动位置。
 *
 * @param el - 目标页面元素
 * @param position - 显示位置
 * @param amount - 变化量
 * @since 1.0.0
 */
const move = (el: HTMLElement, position: string, amount: number) => {
  el[position] = amount
}

/**
 * 提供 ScrollTo 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useScrollTo({
  el,
  position = 'scrollLeft',
  to,
  duration = 500,
  callback
}: ScrollToParams) {
  const isActiveRef = ref(false)
  // 每帧推进 20ms，节奏与缓动不变
  const increment = 20
  let start = 0
  let change = 0
  let currentTime = 0
  // 同一时刻只保留一个待执行的动画帧
  let frameId: number | undefined

  /**
   * 取消待执行的动画帧。
   *
   * @since 1.0.0
   */
  function cancelFrame() {
    if (frameId !== undefined) {
      cancelAnimationFrame(frameId)
      frameId = undefined
    }
  }

  /**
   * 完成：精确落在 to，先结束状态再回调，回调内可再次 start。
   *
   * @since 1.0.0
   */
  function finish() {
    move(el, position, to)
    isActiveRef.value = false
    if (callback) {
      callback()
    }
  }

  /**
   * 按动画进度更新滚动位置。
   *
   * @since 1.0.0
   */
  function animateScroll() {
    frameId = undefined
    if (!unref(isActiveRef)) {
      return
    }
    currentTime += increment
    if (currentTime >= duration) {
      finish()
      return
    }
    move(el, position, easeInOutQuad(currentTime, start, change, duration))
    frameId = requestAnimationFrame(animateScroll)
  }

  /**
   * 开始：取消上一轮动画，从当前位置重新计算并重置进度；duration <= 0 时直接完成。
   *
   * @since 1.0.0
   */
  function run() {
    cancelFrame()
    start = el[position]
    change = to - start
    currentTime = 0
    isActiveRef.value = true
    if (duration <= 0) {
      finish()
      return
    }
    animateScroll()
  }

  /**
   * 停止当前任务。
   *
   * @since 1.0.0
   */
  function stop() {
    cancelFrame()
    isActiveRef.value = false
  }

  // 在组件 / effectScope 内使用时，销毁时停止动画；作用域外调用不受影响
  if (getCurrentScope()) {
    onScopeDispose(stop)
  }

  return { start: run, stop }
}
