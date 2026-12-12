/**
 * 合并短时间内的重复触发。
 *
 * @param fn - 待执行的回调函数
 * @param delay - 延迟
 * @returns 合并短时间内的重复触发的结果
 * @since 1.0.0
 */
export function debounce(fn, delay = 500) {
  let timer
  return function (...args) {
    if (timer) {
      clearTimeout(timer)
      timer = null
    }
    timer = setTimeout(fn.bind(this, ...args), delay)
  }
}
