import type { FormInstance } from 'element-plus'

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

/**
 * 提交前校验整张表单。字段错误由表单展示，校验器自身的异常继续向调用方传递。
 *
 * @param form - 已挂载的表单实例
 * @returns 所有字段通过时返回 true，否则定位到首个错误字段并返回 false
 * @throws 校验器抛出 Error 时向调用方传递异常
 * @since 1.0.0
 */
export const validateForSubmit = (form: FormInstance) =>
  form.validate((valid, fields) => {
    if (!valid && fields) form.scrollToField(Object.keys(fields)[0])
  })
