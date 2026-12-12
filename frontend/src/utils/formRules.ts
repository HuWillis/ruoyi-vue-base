// 必填项：提示文案在校验时按当前语言取值，不刷新页面切换语言后同样生效
export const required = {
  required: true,
  /**
   * 生成当前操作对应的提示内容。
   *
   * @returns 生成当前操作对应的提示内容的结果
   * @since 1.0.0
   */
  message: () => useI18n().t('common.required')
}
