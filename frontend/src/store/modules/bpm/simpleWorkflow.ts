import { store } from '../../index'
import { defineStore } from 'pinia'

export const useWorkFlowStore = defineStore('simpleWorkflow', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: () => ({
    tableId: '',
    isTried: false,
    promoterDrawer: false,
    approverDrawer: false,
    approverConfig1: {},
    copyerDrawer: false,
    copyerConfig: {},
    conditionDrawer: false,
    conditionsConfig1: {
      conditionNodes: []
    },
    userTaskConfig: {}
  }),
  actions: {
    /**
     * 设置表编号。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setTableId(payload) {
      this.tableId = payload
    },
    /**
     * 更新 IsTried 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setIsTried(payload) {
      this.isTried = payload
    },
    /**
     * 更新 Promoter 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setPromoter(payload) {
      this.promoterDrawer = payload
    },
    /**
     * 更新 ApproverDrawer 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setApproverDrawer(payload) {
      this.approverDrawer = payload
    },
    /**
     * 设置审批人配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setApproverConfig(payload) {
      this.approverConfig1 = payload
    },
    /**
     * 更新 CopyerDrawer 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setCopyerDrawer(payload) {
      this.copyerDrawer = payload
    },
    /**
     * 更新 CopyerConfig 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setCopyerConfig(payload) {
      this.copyerConfig = payload
    },
    /**
     * 设置生效条件。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setCondition(payload) {
      this.conditionDrawer = payload
    },
    /**
     * 更新 ConditionsConfig 配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setConditionsConfig(payload) {
      this.conditionsConfig1 = payload
    },
    /**
     * 设置用户任务配置。
     *
     * @param payload - 事件载荷
     * @since 1.0.0
     */
    setUserTaskConfig(payload) {
      this.userTaskConfig = payload
    }
  }
})

/**
 * 提供 WorkFlowStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useWorkFlowStoreWithOut = () => {
  return useWorkFlowStore(store)
}
