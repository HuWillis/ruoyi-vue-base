import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { CandidateStrategy } from './consts'

/**
 * 仅展示设计器支持的策略，沿用租户名称及排序，停用策略仅保留当前配置。
 *
 * @param current - 节点原先选中的策略
 * @returns 可用策略及当前节点的历史选项
 * @since 1.0.0
 */
export const getCandidateStrategies = (current?: number) =>
  getIntDictOptions(DICT_TYPE.BPM_TASK_CANDIDATE_STRATEGY, true).filter(
    (row) =>
      CandidateStrategy[row.value] !== undefined && (row.status !== 1 || row.value === current)
  )
