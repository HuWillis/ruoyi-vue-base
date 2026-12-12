import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { useI18n } from './useI18n'
/**
 * 提供提示内容。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useMessage = () => {
  const { t } = useI18n()
  return {
    /**
     * 消息提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    info(content: string) {
      ElMessage.info(content)
    },
    /**
     * 错误消息。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    error(content: string) {
      ElMessage.error(content)
    },
    /**
     * 成功消息。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    success(content: string) {
      ElMessage.success(content)
    },
    /**
     * 警告消息。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    warning(content: string) {
      ElMessage.warning(content)
    },
    /**
     * 弹出提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    alert(content: string) {
      ElMessageBox.alert(content, t('common.confirmTitle'))
    },
    /**
     * 错误提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    alertError(content: string) {
      ElMessageBox.alert(content, t('common.confirmTitle'), { type: 'error' })
    },
    /**
     * 成功提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    alertSuccess(content: string) {
      ElMessageBox.alert(content, t('common.confirmTitle'), { type: 'success' })
    },
    /**
     * 警告提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    alertWarning(content: string) {
      ElMessageBox.alert(content, t('common.confirmTitle'), { type: 'warning' })
    },
    /**
     * 通知提示。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    notify(content: string) {
      ElNotification.info(content)
    },
    /**
     * 错误通知。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    notifyError(content: string) {
      ElNotification.error(content)
    },
    /**
     * 成功通知。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    notifySuccess(content: string) {
      ElNotification.success(content)
    },
    /**
     * 警告通知。
     *
     * @param content - 内容
     * @since 1.0.0
     */
    notifyWarning(content: string) {
      ElNotification.warning(content)
    },
    /**
     * 确认窗体。
     *
     * @param content - 内容
     * @param tip - 提示信息
     * @returns 确认窗体的结果
     * @since 1.0.0
     */
    confirm(content: string, tip?: string) {
      return ElMessageBox.confirm(content, tip ? tip : t('common.confirmTitle'), {
        confirmButtonText: t('common.ok'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      })
    },
    /**
     * 删除窗体。
     *
     * @param content - 内容
     * @param tip - 提示信息
     * @returns 删除窗体的结果
     * @since 1.0.0
     */
    delConfirm(content?: string, tip?: string) {
      return ElMessageBox.confirm(
        content ? content : t('common.delMessage'),
        tip ? tip : t('common.confirmTitle'),
        {
          confirmButtonText: t('common.ok'),
          cancelButtonText: t('common.cancel'),
          type: 'warning'
        }
      )
    },
    /**
     * 导出窗体。
     *
     * @param content - 内容
     * @param tip - 提示信息
     * @returns 导出窗体的结果
     * @since 1.0.0
     */
    exportConfirm(content?: string, tip?: string) {
      return ElMessageBox.confirm(
        content ? content : t('common.exportMessage'),
        tip ? tip : t('common.confirmTitle'),
        {
          confirmButtonText: t('common.ok'),
          cancelButtonText: t('common.cancel'),
          type: 'warning'
        }
      )
    },
    /**
     * 提交内容。
     *
     * @param content - 内容
     * @param tip - 提示信息
     * @returns 提交内容的结果
     * @since 1.0.0
     */
    prompt(content: string, tip: string) {
      return ElMessageBox.prompt(content, tip, {
        confirmButtonText: t('common.ok'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      })
    }
  }
}
