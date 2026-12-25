/**
 * 为必填项构造校验规则。
 *
 * @returns 组装后的配置对象
 * @since 1.0.0
 */
export function makeRequiredRule() {
  return {
    type: 'Required',
    field: 'formCreate$required',
    title: '是否必填'
  }
}

/**
 * 选择当前语言下的属性配置。
 *
 * @param t - 国际化翻译函数
 * @param prefix - 前缀
 * @param rules - 校验规则
 * @returns 校验规则
 * @since 1.0.0
 */
export const localeProps = (t, prefix, rules) => {
  return rules.map((rule) => {
    if (rule.field === 'formCreate$required') {
      rule.title = t('props.required') || rule.title
    } else if (rule.field && rule.field !== '_optionType') {
      rule.title = t('components.' + prefix + '.' + rule.field) || rule.title
    }
    return rule
  })
}

/**
 * 解析表单组件的  field, title 等字段（递归，如果组件包含子组件）
 *
 * @param rule - 组件的生成规则 https://www.form-create.com/v3/guide/rule
 * @param fields - 解析后表单组件字段
 * @param parentTitle - 如果是子表单，子表单的标题，默认为空
 * @since 1.0.0
 */
export const parseFormFields = (
  rule: Record<string, any>,
  fields: Array<Record<string, any>> = [],
  parentTitle: string = ''
) => {
  const { type, field, $required, title: tempTitle, children } = rule
  if (field && tempTitle) {
    let title = tempTitle
    if (parentTitle) {
      title = `${parentTitle}.${tempTitle}`
    }
    let required = false
    if ($required) {
      required = true
    }
    const item: Record<string, any> = {
      field,
      title,
      type,
      required
    }
    // DONE 子表单 需要处理子表单字段
    // 子表单（表格表单、子表单）：解析其子字段，用于配置子字段权限
    if (isSubForm(rule)) {
      item.children = parseSubFormFields(rule)
    }
    fields.push(item)
  }
  if (children && Array.isArray(children)) {
    children.forEach((rule) => {
      parseFormFields(rule, fields)
    })
  }
}

/** 表格表单（tableForm）的类型 */
export const TABLE_FORM_TYPE = 'tableForm'
/** 子表单（group）的类型 */
export const GROUP_FORM_TYPE = 'group'

/**
 * 是否为子表单：表格表单、子表单，值都是对象数组。
 *
 * @param rule - 校验规则
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isSubForm = (rule?: Record<string, any>) => {
  return rule?.type === TABLE_FORM_TYPE || rule?.type === GROUP_FORM_TYPE
}

/**
 * 解析子表单的子字段：表格表单在 props.columns[].rule，子表单在 props.rule。
 *
 * @param rule - 子表单的生成规则
 * @param includeLinked - 可选的联动新增字段筛选器，默认沿用静态布局
 * @returns 子字段，表格主控件优先展示列名，联动字段使用自己的标题
 * @since 1.0.0
 */
export const parseSubFormFields = (
  rule: Record<string, any>,
  includeLinked?: (field: string) => boolean
) => {
  const fields: Array<{
    /**
     * 绑定的数据字段。
     *
     * @since 1.0.0
     */
    field: string
    /**
     * 显示标题。
     *
     * @since 1.0.0
     */
    title: string
    /**
     * 校验规则。
     *
     * @since 1.0.0
     */
    rule: Record<string, any>
  }> = []
  const addFields = (rules: Array<Record<string, any>>, label?: string) => {
    visitFieldRules(rules, includeLinked, (item, linked) => {
      fields.push({
        field: item.field,
        title: (!linked && label) || item.title || item.field,
        rule: item
      })
    })
  }
  if (rule.type === TABLE_FORM_TYPE) {
    const columns: unknown = rule.props?.columns
    if (!Array.isArray(columns)) return fields
    for (const column of columns) {
      if (!column || typeof column !== 'object' || !Array.isArray(column.rule)) continue
      addFields(column.rule, typeof column.label === 'string' ? column.label : undefined)
    }
  } else if (rule.type === GROUP_FORM_TYPE) {
    addFields(rule.props?.rule)
  }
  return fields
}

/**
 * 收集组件规则中的字段：递归布局组件，不进入字段组件内部。
 *
 * @param rules - 校验规则
 * @param fieldRules - 字段规则
 * @param includeLinked - 按当前表单数据筛选联动字段，字符串数组仅引用现有字段
 * @returns 字段规则
 * @since 1.0.0
 */
export const collectFieldRules = (
  rules?: Array<Record<string, any>>,
  fieldRules: Array<Record<string, any>> = [],
  includeLinked?: (field: string) => boolean
) => {
  visitFieldRules(rules, includeLinked, (rule) => fieldRules.push(rule))
  return fieldRules
}

/** 联动规则可能挂在同一列的主控件下，遍历时保留来源供打印区分列标题。 */
const visitFieldRules = (
  rules: Array<Record<string, any>> | undefined,
  includeLinked: ((field: string) => boolean) | undefined,
  collect: (rule: Record<string, any>, linked: boolean) => void
) => {
  const visit = (items: typeof rules, linked: boolean) => {
    if (!Array.isArray(items)) return
    for (const rule of items) {
      if (!rule || typeof rule !== 'object') continue
      if (!rule.field) {
        visit(rule.children, linked)
        continue
      }
      if (!linked || includeLinked?.(rule.field)) collect(rule, linked)
      if (includeLinked && Array.isArray(rule.control)) {
        for (const control of rule.control) {
          const children = control?.rule
          if (Array.isArray(children) && typeof children[0] !== 'string') visit(children, true)
        }
      }
    }
  }
  visit(rules, false)
}

/**
 * 打印旧表单时将顶层 key 作为字段名，联动控件仅打印流程中已提交的字段。
 *
 * @param rules - 流程定义中的表单规则
 * @param variables - 当前流程的表单值，设计模板时省略以列出全部候选字段
 * @returns 按表单顺序排列的打印字段
 * @since 1.0.0
 */
export const collectPrintFieldRules = (
  rules: Array<Record<string, any>>,
  variables?: Record<string, unknown>
) => {
  const normalized = rules.map((rule) => {
    if (rule?.field != null || rule?.key == null) return rule
    // 布局也可能带有 key，保留其 children 的遍历入口。
    if (rule.children?.length && !rule.control?.length && rule.type !== 'DictSelect') return rule
    return { ...rule, field: String(rule.key) }
  })
  return collectFieldRules(
    normalized,
    [],
    (key) => variables === undefined || Object.prototype.hasOwnProperty.call(variables, key)
  )
}

/**
 * 按行打印，缺失字段留白，显式的 false 和 0 仍交给对应控件格式化。
 *
 * @param row - 当前子表行
 * @param field - 本级字段名
 * @param format - 控件的打印函数
 * @returns 单元格内容
 * @since 1.0.0
 */
export const formatPrintCell = async (
  row: Record<string, unknown>,
  field: string,
  format: (value: unknown) => Promise<string>
) => (Object.prototype.hasOwnProperty.call(row, field) ? format(row[field]) : '')
