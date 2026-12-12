<script lang="ts" setup>
import { PropType } from 'vue'
import { isNumber } from '@/utils/is'
import { useDesign } from '@/hooks/web/useDesign'

defineOptions({ name: 'CountTo' })

const { getPrefixCls } = useDesign()

const prefixCls = getPrefixCls('count-to')

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 开始播放值。
   *
   * @since 1.0.0
   */
  startVal: { type: Number, default: 0 },
  /**
   * 最终值。
   *
   * @since 1.0.0
   */
  endVal: { type: Number, default: 2021 },
  /**
   * 动画时长。
   *
   * @since 1.0.0
   */
  duration: { type: Number, default: 3000 },
  /**
   * 是否自动播放动画, 默认播放。
   *
   * @since 1.0.0
   */
  autoplay: { type: Boolean, default: true },
  /**
   * 显示的小数位数, 默认不显示小数。
   *
   * @since 1.0.0
   */
  decimals: {
    type: Number,
    default: 0,
    /**
     * 校验输入并反馈不满足约束的原因。
     *
     * @param value - 当前取值
     * @returns 输入是否满足校验规则
     * @since 1.0.0
     */
    validator: (value: number) => value >= 0
  },
  /**
   * 小数分隔符号, 默认为点。
   *
   * @since 1.0.0
   */
  decimal: { type: String, default: '.' },
  /**
   * 数字每三位的分隔符, 默认为逗号。
   *
   * @since 1.0.0
   */
  separator: { type: String, default: ',' },
  /**
   * 前缀, 数值前面显示的内容。
   *
   * @since 1.0.0
   */
  prefix: { type: String, default: '' },
  /**
   * 后缀, 数值后面显示的内容。
   *
   * @since 1.0.0
   */
  suffix: { type: String, default: '' },
  /**
   * 是否使用缓动效果, 默认启用。
   *
   * @since 1.0.0
   */
  useEasing: { type: Boolean, default: true },
  /**
   * 根据动画进度计算当前值的缓动函数。
   *
   * @since 1.0.0
   */
  easingFn: {
    type: Function as PropType<(t: number, b: number, c: number, d: number) => number>,
    /**
     * 计算动画当前进度对应的数值。
     *
     * @param t - 国际化翻译函数
     * @param b - 第二个比较值
     * @param c - 当前分量值
     * @param d - 持续时长
     * @returns 当前时刻的动画数值
     * @since 1.0.0
     */
    default(t: number, b: number, c: number, d: number) {
      return (c * (-Math.pow(2, (-10 * t) / d) + 1) * 1024) / 1023 + b
    } // 缓动函数
  }
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['mounted', 'callback'])

/**
 * 格式化编号。
 *
 * @param num - 数量
 * @returns 转换后的值
 * @since 1.0.0
 */
const formatNumber = (num: number | string) => {
  const { decimals, decimal, separator, suffix, prefix } = props
  num = Number(num).toFixed(decimals)
  num += ''
  const x = num.split('.')
  let x1 = x[0]
  const x2 = x.length > 1 ? decimal + x[1] : ''
  const rgx = /(\d+)(\d{3})/
  if (separator && !isNumber(separator)) {
    while (rgx.test(x1)) {
      x1 = x1.replace(rgx, '$1' + separator + '$2')
    }
  }
  return prefix + x1 + x2 + suffix
}

const state = reactive<{
  /**
   * 动画起始值。
   *
   * @since 1.0.0
   */
  localStartVal: number
  /**
   * 展示当前计数值。
   *
   * @since 1.0.0
   */
  printVal: number | null
  /**
   * 展示值。
   *
   * @since 1.0.0
   */
  displayValue: string
  /**
   * 是否启用 paused。
   *
   * @since 1.0.0
   */
  paused: boolean
  /**
   * 本地时长。
   *
   * @since 1.0.0
   */
  localDuration: number | null
  /**
   * 开始时间。
   *
   * @since 1.0.0
   */
  startTime: number | null
  /**
   * 时间戳。
   *
   * @since 1.0.0
   */
  timestamp: number | null
  /**
   * 待执行的动画帧编号。
   *
   * @since 1.0.0
   */
  rAF: any
  /**
   * 剩余时间。
   *
   * @since 1.0.0
   */
  remaining: number | null
}>({
  localStartVal: props.startVal,
  displayValue: formatNumber(props.startVal),
  printVal: null,
  paused: false,
  localDuration: props.duration,
  startTime: null,
  timestamp: null,
  remaining: null,
  rAF: null
})

const displayValue = toRef(state, 'displayValue')

onMounted(() => {
  if (props.autoplay) {
    start()
  }
  emit('mounted')
})

const getCountDown = computed(() => {
  return props.startVal > props.endVal
})

watch([() => props.startVal, () => props.endVal], () => {
  if (props.autoplay) {
    start()
  }
})

/**
 * 启动当前任务。
 *
 * @since 1.0.0
 */
const start = () => {
  const { startVal, duration } = props
  state.localStartVal = startVal
  state.startTime = null
  state.localDuration = duration
  state.paused = false
  pause()
  state.rAF = requestAnimationFrame(count)
}

/**
 * 切换暂停和继续状态。
 *
 * @since 1.0.0
 */
const pauseResume = () => {
  if (state.paused) {
    resume()
    state.paused = false
  } else {
    pause()
    state.paused = true
  }
}

/**
 * 暂停当前任务。
 *
 * @since 1.0.0
 */
const pause = () => {
  if (state.rAF) cancelAnimationFrame(state.rAF)
  state.rAF = null
}

/**
 * 继续被暂停的任务。
 *
 * @since 1.0.0
 */
const resume = () => {
  state.startTime = null
  state.localDuration = +(state.remaining as number)
  state.localStartVal = +(state.printVal as number)
  pause()
  state.rAF = requestAnimationFrame(count)
}

/**
 * 恢复初始状态。
 *
 * @since 1.0.0
 */
const reset = () => {
  state.startTime = null
  pause()
  state.displayValue = formatNumber(props.startVal)
}

/**
 * 统计满足条件的元素数量。
 *
 * @param timestamp - 时间戳
 * @since 1.0.0
 */
const count = (timestamp: number) => {
  const { useEasing, easingFn, endVal } = props
  if (!state.startTime) state.startTime = timestamp
  state.timestamp = timestamp
  const progress = timestamp - state.startTime
  state.remaining = (state.localDuration as number) - progress
  if (useEasing) {
    if (unref(getCountDown)) {
      state.printVal =
        state.localStartVal -
        easingFn(progress, 0, state.localStartVal - endVal, state.localDuration as number)
    } else {
      state.printVal = easingFn(
        progress,
        state.localStartVal,
        endVal - state.localStartVal,
        state.localDuration as number
      )
    }
  } else {
    if (unref(getCountDown)) {
      state.printVal =
        state.localStartVal -
        (state.localStartVal - endVal) * (progress / (state.localDuration as number))
    } else {
      state.printVal =
        state.localStartVal +
        (endVal - state.localStartVal) * (progress / (state.localDuration as number))
    }
  }
  if (unref(getCountDown)) {
    state.printVal = state.printVal < endVal ? endVal : state.printVal
  } else {
    state.printVal = state.printVal > endVal ? endVal : state.printVal
  }
  state.displayValue = formatNumber(state.printVal!)
  if (progress < (state.localDuration as number)) {
    state.rAF = requestAnimationFrame(count)
  } else {
    emit('callback')
  }
}

defineExpose({
  pauseResume,
  reset,
  start,
  pause
})

onBeforeUnmount(pause)
</script>

<template>
  <span :class="prefixCls">
    {{ displayValue }}
  </span>
</template>
