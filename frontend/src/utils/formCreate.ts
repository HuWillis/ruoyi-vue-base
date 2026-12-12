/**
 * 针对 https://github.com/xaboy/form-create-designer 封装的工具类
 */
import { isRef } from 'vue'
import formCreate from '@form-create/element-ui'

/**
 * 编码表单 Conf。
 *
 * @param designerRef - 设计器实例引用
 * @returns 编码表单 Conf的结果
 * @since 1.0.0
 */
export const encodeConf = (designerRef: object) => {
  // @ts-ignore
  // 关联案例：https://gitee.com/yudaocode/yudao-ui-admin-vue3/pulls/834/
  return formCreate.toJson(designerRef.value.getOption())
}

/**
 * 解码表单 Conf。
 *
 * @param conf - 配置选项
 * @returns 解码表单 Conf的结果
 * @since 1.0.0
 */
export const decodeConf = (conf: string) => {
  return formCreate.parseJson(conf)
}

/**
 * 编码表单 Fields。
 *
 * @param designerRef - 设计器实例引用
 * @returns 表单字段集合
 * @since 1.0.0
 */
export const encodeFields = (designerRef: object) => {
  // @ts-ignore
  const rule = designerRef.value.getRule()
  const fields: string[] = []
  rule.forEach((item: any) => {
    fields.push(formCreate.toJson(item))
  })
  return fields
}

/**
 * 解码表单 Fields。
 *
 * @param fields - 表单字段集合
 * @returns 校验规则
 * @since 1.0.0
 */
export const decodeFields = (fields: string[]) => {
  const rule: object[] = []
  fields.forEach((item) => {
    rule.push(formCreate.parseJson(item))
  })
  return rule
}

/**
 * 设置表单的 Conf 和 Fields，适用 FcDesigner 场景。
 *
 * @param designerRef - 设计器实例引用
 * @param conf - 配置选项
 * @param fields - 表单字段集合
 * @since 1.0.0
 */
export const setConfAndFields = (designerRef: object, conf: string, fields: string[]) => {
  // @ts-ignore
  designerRef.value.setOption(decodeConf(conf))
  // @ts-ignore
  designerRef.value.setRule(decodeFields(fields))
}

/**
 * 设置表单的 Conf 和 Fields，适用 form-create 场景。
 *
 * @param detailPreview - 详情预览
 * @param conf - 配置选项
 * @param fields - 表单字段集合
 * @param value - 当前取值
 * @since 1.0.0
 */
export const setConfAndFields2 = (
  detailPreview: object,
  conf: string,
  fields: string[],
  value?: object
) => {
  if (isRef(detailPreview)) {
    // @ts-ignore
    detailPreview = detailPreview.value
  }

  // @ts-ignore
  detailPreview.option = decodeConf(conf)
  // @ts-ignore
  detailPreview.rule = decodeFields(fields)

  if (value) {
    // @ts-ignore
    detailPreview.value = value
  }
}
