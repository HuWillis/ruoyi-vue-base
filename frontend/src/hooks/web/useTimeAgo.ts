import { useTimeAgo as useTimeAgoCore, UseTimeAgoMessages } from '@vueuse/core'
import { useLocaleStoreWithOut } from '@/store/modules/locale'

// 按语言注册表的全部语言配置词表：注册表新增语言而这里未补齐时，类型检查会报错
const TIME_AGO_MESSAGE_MAP: Record<LocaleType, UseTimeAgoMessages> = {
  'zh-CN': {
    justNow: '刚刚',
    invalid: '无效时间',
    /**
     * 生成过去时间的提示文本。
     *
     * @param n - 待格式化的数值
     * @returns 生成过去时间的提示文本的结果
     * @since 1.0.0
     */
    past: (n) => (n.match(/\d/) ? `${n}前` : n),
    /**
     * 生成未来时间的提示文本。
     *
     * @param n - 待格式化的数值
     * @returns 生成未来时间的提示文本的结果
     * @since 1.0.0
     */
    future: (n) => (n.match(/\d/) ? `${n}后` : n),
    /**
     * 格式化月份间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化月份间隔的结果
     * @since 1.0.0
     */
    month: (n, past) => (n === 1 ? (past ? '上个月' : '下个月') : `${n} 个月`),
    /**
     * 格式化年份间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化年份间隔的结果
     * @since 1.0.0
     */
    year: (n, past) => (n === 1 ? (past ? '去年' : '明年') : `${n} 年`),
    /**
     * 格式化天数间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化天数间隔的结果
     * @since 1.0.0
     */
    day: (n, past) => (n === 1 ? (past ? '昨天' : '明天') : `${n} 天`),
    /**
     * 格式化周数间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化周数间隔的结果
     * @since 1.0.0
     */
    week: (n, past) => (n === 1 ? (past ? '上周' : '下周') : `${n} 周`),
    /**
     * 格式化小时间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化小时间隔的结果
     * @since 1.0.0
     */
    hour: (n) => `${n} 小时`,
    /**
     * 格式化分钟间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化分钟间隔的结果
     * @since 1.0.0
     */
    minute: (n) => `${n} 分钟`,
    /**
     * 格式化秒数间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化秒数间隔的结果
     * @since 1.0.0
     */
    second: (n) => `${n} 秒`
  },
  en: {
    justNow: 'just now',
    invalid: 'Invalid Date',
    /**
     * 生成过去时间的提示文本。
     *
     * @param n - 待格式化的数值
     * @returns 生成过去时间的提示文本的结果
     * @since 1.0.0
     */
    past: (n) => (n.match(/\d/) ? `${n} ago` : n),
    /**
     * 生成未来时间的提示文本。
     *
     * @param n - 待格式化的数值
     * @returns 生成未来时间的提示文本的结果
     * @since 1.0.0
     */
    future: (n) => (n.match(/\d/) ? `in ${n}` : n),
    /**
     * 格式化月份间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化月份间隔的结果
     * @since 1.0.0
     */
    month: (n, past) =>
      n === 1 ? (past ? 'last month' : 'next month') : `${n} month${n > 1 ? 's' : ''}`,
    /**
     * 格式化年份间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化年份间隔的结果
     * @since 1.0.0
     */
    year: (n, past) =>
      n === 1 ? (past ? 'last year' : 'next year') : `${n} year${n > 1 ? 's' : ''}`,
    /**
     * 格式化天数间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化天数间隔的结果
     * @since 1.0.0
     */
    day: (n, past) => (n === 1 ? (past ? 'yesterday' : 'tomorrow') : `${n} day${n > 1 ? 's' : ''}`),
    /**
     * 格式化周数间隔。
     *
     * @param n - 待格式化的数值
     * @param past - 是否为过去的时间
     * @returns 格式化周数间隔的结果
     * @since 1.0.0
     */
    week: (n, past) =>
      n === 1 ? (past ? 'last week' : 'next week') : `${n} week${n > 1 ? 's' : ''}`,
    /**
     * 格式化小时间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化小时间隔的结果
     * @since 1.0.0
     */
    hour: (n) => `${n} hour${n > 1 ? 's' : ''}`,
    /**
     * 格式化分钟间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化分钟间隔的结果
     * @since 1.0.0
     */
    minute: (n) => `${n} minute${n > 1 ? 's' : ''}`,
    /**
     * 格式化秒数间隔。
     *
     * @param n - 待格式化的数值
     * @returns 格式化秒数间隔的结果
     * @since 1.0.0
     */
    second: (n) => `${n} second${n > 1 ? 's' : ''}`
  }
}

/**
 * 将日期显示为相对当前时间的描述。
 *
 * @param time - 时间
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useTimeAgo = (time: Date | number | string) => {
  const localeStore = useLocaleStoreWithOut()

  // 词表随无刷新语言切换：VueUse 的 messages 不接受 ref，这里用 getter，
  // 由其内部 computed 每次格式化时读取当前语言并建立依赖，共用同一时钟
  const timeAgo = useTimeAgoCore(time, {
    /**
     * 读取当前语言的翻译资源。
     *
     * @returns 读取当前语言的翻译资源的结果
     * @since 1.0.0
     */
    get messages() {
      return TIME_AGO_MESSAGE_MAP[localeStore.getCurrentLocale.lang]
    }
  })

  return timeAgo
}
