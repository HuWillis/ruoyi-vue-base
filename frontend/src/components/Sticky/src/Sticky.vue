<script lang="ts" setup>
import { isClient, useEventListener, useWindowSize } from '@vueuse/core'
import type { CSSProperties } from 'vue'

defineOptions({ name: 'Sticky' })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 距离顶部或者底部的距离(单位px)
   *
   * @since 1.0.0
   */
  offset: { type: Number, default: 0 },
  /**
   * 设置元素的堆叠顺序。
   *
   * @since 1.0.0
   */
  zIndex: { type: Number, default: 999 },
  /**
   * 设置指定的class。
   *
   * @since 1.0.0
   */
  className: { type: String, default: '' },
  /**
   * 定位方式，默认为(top)，表示距离顶部位置，可以设置为top或者bottom。
   *
   * @since 1.0.0
   */
  position: {
    type: String,
    /**
     * 校验输入并反馈不满足约束的原因。
     *
     * @param value - 当前取值
     * @returns 输入是否满足校验规则
     * @since 1.0.0
     */
    validator: function (value: string) {
      return ['top', 'bottom'].indexOf(value) !== -1
    },
    default: 'top'
  }
})
const width = ref('auto' as string)
const height = ref('auto' as string)
const isSticky = ref(false)
const refSticky = shallowRef<HTMLElement>()
const scrollContainer = shallowRef<HTMLElement | Window>()
const { height: windowHeight } = useWindowSize()
onMounted(() => {
  height.value = refSticky.value?.getBoundingClientRect().height + 'px'

  scrollContainer.value = getScrollContainer(refSticky.value!, true)
  useEventListener(scrollContainer, 'scroll', handleScroll)
  useEventListener('resize', handleResize)
  handleScroll()
})
onActivated(() => {
  handleScroll()
})

/**
 * 转换为驼峰标识。
 *
 * @param str - 待处理的字符串
 * @returns 处理后的文本
 * @since 1.0.0
 */
const camelize = (str: string): string => {
  return str.replace(/-(\w)/g, (_, c) => (c ? c.toUpperCase() : ''))
}

/**
 * 获取自定义样式。
 *
 * @param element - 目标元素
 * @param styleName - 样式名称
 * @returns 处理后的文本
 * @since 1.0.0
 */
const getStyle = (element: HTMLElement, styleName: keyof CSSProperties): string => {
  if (!isClient || !element || !styleName) return ''

  let key = camelize(styleName)
  if (key === 'float') key = 'cssFloat'
  try {
    const style = element.style[styleName]
    if (style) return style
    const computed = document.defaultView?.getComputedStyle(element, '')
    return computed ? computed[styleName] : ''
  } catch {
    return element.style[styleName]
  }
}
/**
 * 判断是否符合 Scroll 条件。
 *
 * @param el - 目标页面元素
 * @param isVertical - 是否纵向排列
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isScroll = (el: HTMLElement, isVertical?: boolean): boolean => {
  if (!isClient) return false
  const key = (
    {
      undefined: 'overflow',
      true: 'overflow-y',
      false: 'overflow-x'
    } as const
  )[String(isVertical)]!
  const overflow = getStyle(el, key)
  return ['scroll', 'auto', 'overlay'].some((s) => overflow.includes(s))
}

/**
 * 读取 ScrollContainer 信息。
 *
 * @param el - 目标页面元素
 * @param isVertical - 是否纵向排列
 * @returns  ScrollContainer 信息
 * @since 1.0.0
 */
const getScrollContainer = (
  el: HTMLElement,
  isVertical: boolean
): Window | HTMLElement | undefined => {
  if (!isClient) return
  let parent = el
  while (parent) {
    if ([window, document, document.documentElement].includes(parent)) return window
    if (isScroll(parent, isVertical)) return parent
    parent = parent.parentNode as HTMLElement
  }
  return parent
}

/**
 * 处理 Scroll 事件。
 *
 * @since 1.0.0
 */
const handleScroll = () => {
  width.value = refSticky.value!.getBoundingClientRect().width! + 'px'
  if (props.position === 'top') {
    const offsetTop = refSticky.value?.getBoundingClientRect().top
    if (offsetTop !== undefined && offsetTop < props.offset) {
      sticky()
      return
    }
    reset()
  } else {
    const offsetBottom = refSticky.value?.getBoundingClientRect().bottom

    if (offsetBottom !== undefined && offsetBottom > windowHeight.value - props.offset) {
      sticky()
      return
    }
    reset()
  }
}
/**
 * 处理 Resize 事件。
 *
 * @since 1.0.0
 */
const handleResize = () => {
  if (isSticky.value && refSticky.value) {
    width.value = refSticky.value.getBoundingClientRect().width + 'px'
  }
}
/**
 * 更新吸顶状态。
 *
 * @since 1.0.0
 */
const sticky = () => {
  if (isSticky.value) {
    return
  }
  isSticky.value = true
}
/**
 * 恢复初始状态。
 *
 * @since 1.0.0
 */
const reset = () => {
  if (!isSticky.value) {
    return
  }
  width.value = 'auto'
  isSticky.value = false
}
</script>
<template>
  <div ref="refSticky" :style="{ height: height, zIndex: zIndex }">
    <div
      :class="className"
      :style="{
        top: position === 'top' ? offset + 'px' : '',
        bottom: position !== 'top' ? offset + 'px' : '',
        zIndex: zIndex,
        position: isSticky ? 'fixed' : 'static',
        width: width,
        height: height
      }"
    >
      <slot>
        <div>sticky</div>
      </slot>
    </div>
  </div>
</template>
