import { Slots } from 'vue'
import { isFunction } from '@/utils/is'

/**
 * 读取 Slot 信息。
 *
 * @param slots - 组件插槽集合
 * @param slot - 当前插槽
 * @param data - 当前数据项
 * @returns  Slot 信息
 * @since 1.0.0
 */
export const getSlot = (slots: Slots, slot = 'default', data?: Recordable) => {
  // Reflect.has 判断一个对象是否存在某个属性
  if (!slots || !Reflect.has(slots, slot)) {
    return null
  }
  if (!isFunction(slots[slot])) {
    console.error(`${slot} is not a function!`)
    return null
  }
  const slotFn = slots[slot]
  if (!slotFn) return null
  return slotFn(data)
}
