import { defineStore } from 'pinia'
import { store } from '@/store'

/**
 * 锁信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface lockInfo {
  /**
   * 是否处于锁屏状态。
   *
   * @since 1.0.0
   */
  isLock?: boolean
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password?: string
}

/**
 * 锁状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface LockState {
  /**
   * 锁信息。
   *
   * @since 1.0.0
   */
  lockInfo: lockInfo
}

export const useLockStore = defineStore('lock', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: (): LockState => {
    return {
      lockInfo: {
        // isLock: false, // 是否锁定屏幕
        // password: '' // 锁屏密码
      }
    }
  },
  getters: {
    /**
     * 获取锁信息。
     *
     * @returns 锁信息
     * @since 1.0.0
     */
    getLockInfo(): lockInfo {
      return this.lockInfo
    }
  },
  actions: {
    /**
     * 设置锁信息。
     *
     * @param lockInfo - 锁信息
     * @since 1.0.0
     */
    setLockInfo(lockInfo: lockInfo) {
      this.lockInfo = lockInfo
    },
    /**
     * 重置锁信息。
     *
     * @since 1.0.0
     */
    resetLockInfo() {
      this.lockInfo = {}
    },
    /**
     * 解除当前锁定状态。
     *
     * @param password - 用户密码
     * @since 1.0.0
     */
    unLock(password: string) {
      if (this.lockInfo?.password === password) {
        this.resetLockInfo()
        return true
      } else {
        return false
      }
    }
  },
  persist: true
})

/**
 * 提供 LockStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useLockStoreWithOut = () => {
  return useLockStore(store)
}
