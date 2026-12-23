<script setup lang="ts">
import * as ProcessInstanceApi from '@/api/bpm/processInstance'
import * as AreaApi from '@/api/system/area'
import * as DeptApi from '@/api/system/dept'
import * as UserApi from '@/api/system/user'
import { useDictStore } from '@/store/modules/dict'
import { getTenantContext } from '@/utils/auth'
import { useUserStore } from '@/store/modules/user'
import { formatDate } from '@/utils/formatTime'
import { DICT_TYPE, getDictLabel, getDictOptions } from '@/utils/dict'
import { decodeFields } from '@/utils/formCreate'
import {
  collectPrintFieldRules,
  formatPrintCell,
  isSubForm,
  parseSubFormFields
} from '@/components/FormCreate/src/utils'
import { getApiSelectOptions } from '@/components/FormCreate/src/components/useApiSelect'
import { FieldPermissionType } from '@/components/SimpleProcessDesignerV2/src/consts'
import {
  getSubFieldPermission,
  getSubFieldPermissionField
} from '@/components/SimpleProcessDesignerV2/src/utils'
import { loadTenantImage } from '@/hooks/web/useTenantFile'
import { registerComponent } from '@/utils/routerHelper'

/**
 * 表单字段项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface FormFieldItem {
  /**
   * 渲染用的HTML内容。
   *
   * @since 1.0.0
   */
  html: string
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
}

/**
 * 表单字段选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface FormFieldOption {
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label?: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value?: unknown
}

/**
 * 表单字段规则。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type FormFieldRule = Record<string, unknown> & {
  /**
   * 绑定的数据字段。
   *
   * @since 1.0.0
   */
  field?: string
  /**
   * 可选项列表。
   *
   * @since 1.0.0
   */
  options?: FormFieldOption[]
  /**
   * 组件接收的属性。
   *
   * @since 1.0.0
   */
  props?: Record<string, unknown>
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title?: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: string
}

/**
 * PrintableRecord 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type PrintableRecord = Record<string, unknown>

/**
 * 地区节点。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface AreaNode {
  /**
   * 下级节点列表。
   *
   * @since 1.0.0
   */
  children?: AreaNode[]
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
}

/**
 * PrintLookupMaps 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface PrintLookupMaps {
  /**
   * 接口选择选项映射表。
   *
   * @since 1.0.0
   */
  apiSelectOptionsMap: Map<string, FormFieldOption[]>
  /**
   * 地区映射表。
   *
   * @since 1.0.0
   */
  areaMap: Map<string, string>
  /**
   * 部门映射表。
   *
   * @since 1.0.0
   */
  deptMap: Map<string, string>
  /**
   * 用户映射表。
   *
   * @since 1.0.0
   */
  userMap: Map<string, string>
}

const userStore = useUserStore()
const dictStore = useDictStore()
const message = useMessage()

const visible = ref(false)
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)

const printData = ref()
const userName = computed(() => userStore.user.nickname ?? '')
const printTime = ref(formatDate(new Date(), 'YYYY-MM-DD HH:mm'))
const formFields = ref<FormFieldItem[]>([])
const printMetadata = ref<Record<string, string>>({})
/**
 * 表单字段权限，沿用审批详情的计算结果。
 *
 * @since 1.0.0
 */
const fieldsPermission = ref<Record<string, string>>()
const BusinessFormComponent = shallowRef<any>()

// 关闭旧预览并作废在途请求，即使快速切回原租户也不能复用旧打印内容。
let printSession = 0
const clearPreview = () => {
  visible.value = false
  printData.value = undefined
  printMetadata.value = {}
  formFields.value = []
  fieldsPermission.value = undefined
  BusinessFormComponent.value = undefined
}

watch(
  () => dictStore.scope,
  (_, previous) => {
    if (!previous) return
    ++printSession
    clearPreview()
  },
  { flush: 'sync' }
)

/**
 * 打开当前面板并准备展示数据。
 *
 * @param id - 记录编号
 * @param formFieldsPermission - 表单字段权限
 * @since 1.0.0
 */
const open = async (id: string, formFieldsPermission?: Record<string, string>) => {
  if (loading.value) return
  const tenantScope = getTenantContext().scope
  const session = ++printSession
  const isCurrent = () => session === printSession && tenantScope === getTenantContext().scope
  clearPreview()
  loading.value = true
  fieldsPermission.value = formFieldsPermission
  try {
    const data = await ProcessInstanceApi.getProcessInstancePrintData(id)
    if (!isCurrent()) return
    // 打印使用独立副本，避免浏览器打开打印窗口后再发起未认证的图片请求。
    const tasks = await Promise.all(
      (data.tasks ?? []).map(async (item: { signPicUrl?: string }) => {
        if (!item.signPicUrl) return item
        const signPicUrl = await loadPrintImage(item.signPicUrl)
        return { ...item, signPicUrl, signPicUnavailable: !signPicUrl }
      })
    )
    // 模板和默认打印页都把标签写入静态内容，不能在字典未到达时先用编码占位。
    if (!isCurrent()) return
    const ready = await dictStore.waitForDict()
    if (!isCurrent()) return
    if (!ready) {
      message.error('打印所需的字典加载失败，请重新点击打印')
      return
    }
    printData.value = { ...data, tasks }
    printTime.value = formatDate(new Date(), 'YYYY-MM-DD HH:mm')
    initPrintMetadata()
    await parseFormFields()
    if (!isCurrent()) return
    initBusinessFormComponent()
    visible.value = true
  } finally {
    if (!visible.value) clearPreview()
    loading.value = false
  }
}
defineExpose({ open })

/**
 * 初始化业务表单组件。
 *
 * @since 1.0.0
 */
const initBusinessFormComponent = () => {
  const businessFormPath =
    printData.value?.processInstance?.processDefinition?.formCustomViewPath || ''
  BusinessFormComponent.value = businessFormPath ? registerComponent(businessFormPath) : undefined
}

/**
 * 解析表单字段。
 *
 * @since 1.0.0
 */
const parseFormFields = async () => {
  if (!printData.value) return

  const formFieldsObj = decodeFields(
    printData.value.processInstance.processDefinition?.formFields || []
  ) as FormFieldRule[]
  // 布局组件（栅格、卡片等）中的字段，同样需要打印
  const processVariables = printData.value.processInstance.formVariables ?? {}
  const fieldRules = collectPrintFieldRules(formFieldsObj, processVariables) as FormFieldRule[]
  const lookupMaps = await loadPrintLookupMaps(
    fieldRules.flatMap((rule) => collectPrintFields(rule, [processVariables[String(rule.field)]]))
  )
  const res: FormFieldItem[] = []

  for (const item of fieldRules) {
    const fieldKey = String(item.field ?? '')
    // 隐藏的字段不打印；子表单的子字段都隐藏时，与审批页一致，整个子表单不打印
    if (
      fieldsPermission.value?.[fieldKey] === FieldPermissionType.NONE ||
      isSubFormFieldsHidden(item, [processVariables[fieldKey]])
    ) {
      continue
    }
    const id = fieldKey
    const name = String(item.title ?? fieldKey)
    const variable = processVariables[fieldKey]
    const html = await formatPrintField(item, variable, lookupMaps)

    res.push({ id, name, html })
  }
  formFields.value = res
}

/**
 * 读取 RuleProp 信息。
 *
 * @param rule - 校验规则
 * @param key - 唯一键
 * @returns  RuleProp 信息
 * @since 1.0.0
 */
const getRuleProp = (rule: FormFieldRule, key: string) => {
  return rule?.[key] ?? rule?.props?.[key]
}

/**
 * 判断是否符合 PrintableRecord 条件。
 *
 * @param value - 当前取值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isPrintableRecord = (value: unknown): value is PrintableRecord => {
  return typeof value === 'object' && value !== null
}

/**
 * 获取记录值。
 *
 * @param record - 记录
 * @param key - 唯一键
 * @returns 记录值
 * @since 1.0.0
 */
const getRecordValue = (record: PrintableRecord, key: string) => {
  return record[key]
}

/**
 * 判断是否为不空值字符串。
 *
 * @param value - 当前取值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isNotEmptyString = (value: string) => value.length > 0

/**
 * 判断是否为空值值。
 *
 * @param value - 当前取值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isEmptyValue = (value: unknown) => value === undefined || value === null || value === ''

/**
 * 转换为值数组。
 *
 * @param value - 当前取值
 * @returns 当前取值
 * @since 1.0.0
 */
const toValueArray = (value: unknown) => {
  if (Array.isArray(value)) {
    return value
  }
  if (isEmptyValue(value)) {
    return []
  }
  return [value]
}

/**
 * 转义文本中的HTML特殊字符。
 *
 * @param value - 当前取值
 * @returns 转义文本中的HTML特殊字符的结果
 * @since 1.0.0
 */
const escapeHtml = (value: unknown) => {
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

/**
 * 尝试格式日期。
 *
 * @param value - 当前取值
 * @returns 尝试格式日期的结果
 * @since 1.0.0
 */
const tryFormatDate = (value: unknown) => {
  if (isEmptyValue(value)) {
    return ''
  }
  const formatted = formatDate(value as Date | number | string)
  return formatted === 'Invalid Date' ? escapeHtml(value) : formatted
}

/**
 * 格式化日期值。
 *
 * @param value - 当前取值
 * @returns 转换后的值
 * @since 1.0.0
 */
const formatDateValue = (value: unknown) => {
  if (Array.isArray(value)) {
    return value.map((item) => tryFormatDate(item)).join(' ~ ')
  }
  return tryFormatDate(value)
}

/**
 * 格式化基础类型的表单值。
 *
 * @param value - 当前取值
 * @returns 处理后的文本
 * @since 1.0.0
 */
const formatPrimitiveValue = (value: unknown): string => {
  if (isEmptyValue(value)) {
    return ''
  }
  if (Array.isArray(value)) {
    return value
      .map((item) => formatPrimitiveValue(item))
      .filter((s) => isNotEmptyString(s))
      .join(', ')
  }
  if (typeof value === 'boolean') {
    return value ? '是' : '否'
  }
  if (isPrintableRecord(value)) {
    const displayValue =
      getRecordValue(value, 'label') ??
      getRecordValue(value, 'name') ??
      getRecordValue(value, 'url') ??
      getRecordValue(value, 'value') ??
      JSON.stringify(value)
    return escapeHtml(displayValue)
  }
  return escapeHtml(value)
}

/**
 * 历史图片可能已被删除或无权读取，逐张处理，打印时明确标识缺失内容。
 *
 * @param url 图片的原始地址
 * @returns 打印用地址，加载失败时返回空串
 * @since 1.0.0
 */
const loadPrintImage = async (url: string) => {
  try {
    return await loadTenantImage(url)
  } catch {
    // 请求层提供错误提示，打印件也要标明缺失，不能回退到未鉴权地址。
    return ''
  }
}

/**
 * 生成单张图片的打印内容。
 *
 * @param url - 访问地址
 * @returns 创建的单张图片的打印内容
 * @since 1.0.0
 */
const createImageHtml = (url: string) => {
  const imgEl = document.createElement('img')
  imgEl.setAttribute('src', url)
  imgEl.setAttribute('style', 'max-width: 600px; max-height: 300px;')
  return imgEl.outerHTML
}

/**
 * 将图片列表渲染到打印内容中。
 *
 * @param value - 当前取值
 * @returns 供后续渲染使用的内容
 * @since 1.0.0
 */
const renderImageListHtml = async (value: unknown) => {
  const images = await Promise.all(
    toValueArray(value).map(async (item) => {
      let url: string | undefined
      if (typeof item === 'string') {
        url = item
      } else if (isPrintableRecord(item)) {
        const recordUrl = getRecordValue(item, 'url')
        url = recordUrl ? String(recordUrl) : undefined
      }
      if (!url) return ''
      const src = await loadPrintImage(url)
      return src ? createImageHtml(src) : '图片加载失败'
    })
  )
  return images.filter(isNotEmptyString).join('<br/>')
}

/**
 * 为文件生成可访问的链接。
 *
 * @param file - 文件对象
 * @returns 创建的件生成可访问的链接
 * @since 1.0.0
 */
const createFileLinkHtml = (file: unknown) => {
  const record = isPrintableRecord(file) ? file : undefined
  const recordUrl = record ? getRecordValue(record, 'url') : undefined
  const url = typeof file === 'string' ? file : String(recordUrl ?? '')
  if (!url) {
    return ''
  }
  const linkEl = document.createElement('a')
  linkEl.setAttribute('href', url)
  linkEl.setAttribute('target', '_blank')
  linkEl.setAttribute('rel', 'noopener noreferrer')
  const fallbackName = url.slice(Math.max(0, url.lastIndexOf('/') + 1)) || url
  const recordName = record ? getRecordValue(record, 'name') : undefined
  linkEl.textContent = recordName ? String(recordName) : fallbackName
  return linkEl.outerHTML
}

/**
 * 将附件列表转换为可打印的链接。
 *
 * @param value - 当前取值
 * @returns 供后续渲染使用的内容
 * @since 1.0.0
 */
const renderFileListHtml = (value: unknown) => {
  return toValueArray(value)
    .map((item) => createFileLinkHtml(item))
    .filter((s) => isNotEmptyString(s))
    .join('<br/>')
}

/**
 * 将选项值转换为可读标签。
 *
 * @param value - 当前取值
 * @param options - 可选项列表
 * @returns 按输入顺序生成的结果列表
 * @since 1.0.0
 */
const mapValuesWithOptions = (value: unknown, options: FormFieldOption[] = []) => {
  const values = toValueArray(value)
  const labels = values
    .map((item) => {
      const matched = options.find(
        (option) => option?.value === item || String(option?.value ?? '') === String(item)
      )
      return escapeHtml(matched?.label ?? String(item))
    })
    .filter((s) => isNotEmptyString(s))
  return labels.join(', ')
}

/**
 * 展开地区树以便按编号查询。
 *
 * @param list - 记录列表
 * @param map - 映射表
 * @returns 映射表
 * @since 1.0.0
 */
const flattenAreaTree = (list: AreaNode[] = [], map: Map<string, string> = new Map()) => {
  list.forEach((item) => {
    if (item.id !== undefined) {
      map.set(String(item.id), item.name)
    }
    if (Array.isArray(item.children) && item.children.length > 0) {
      flattenAreaTree(item.children, map)
    }
  })
  return map
}

/**
 * 从标签映射中解析显示值。
 *
 * @param value - 当前取值
 * @param labelMap - 标签映射表
 * @param separator - 分隔符
 * @returns 按输入顺序生成的结果列表
 * @since 1.0.0
 */
const mapValueWithLabelMap = (value: unknown, labelMap: Map<string, string>, separator = ', ') => {
  const values = toValueArray(value)
  const labels = values
    .map((item) => escapeHtml(labelMap.get(String(item)) ?? String(item)))
    .filter((s) => isNotEmptyString(s))
  return labels.length > 0 ? labels.join(escapeHtml(separator)) : formatPrimitiveValue(values)
}

/**
 * 加载打印字段所需的值和标签映射。
 *
 * @param formFieldsObj - 表单字段Obj
 * @returns 异步操作完成后的结果
 * @since 1.0.0
 */
const loadPrintLookupMaps = async (formFieldsObj: FormFieldRule[]) => {
  const hasAreaSelect = formFieldsObj.some((item) => item.type === 'AreaSelect')
  const hasUserSelect = formFieldsObj.some((item) => item.type === 'UserSelect')
  const hasDeptSelect = formFieldsObj.some((item) => item.type === 'DeptSelect')

  const [areaList, userList, deptList] = await Promise.all([
    hasAreaSelect ? AreaApi.getAreaTree() : Promise.resolve([]),
    hasUserSelect ? UserApi.getSimpleUserList() : Promise.resolve([]),
    hasDeptSelect ? DeptApi.getSimpleDeptList() : Promise.resolve([])
  ])

  // 接口选择器：按组件配置请求选项，用于打印选项名称；请求失败时，打印原值
  const apiSelectOptionsMap = new Map<string, FormFieldOption[]>()
  await Promise.all(
    formFieldsObj
      .filter((item) => item.type === 'ApiSelect' && getRuleProp(item, 'returnType') !== 'name')
      .map(async (item) => {
        const key = getApiSelectKey(item)
        if (apiSelectOptionsMap.has(key)) {
          return
        }
        apiSelectOptionsMap.set(key, [])
        try {
          apiSelectOptionsMap.set(key, (await getApiSelectOptions(getApiSelectProps(item))) ?? [])
        } catch (e) {
          console.warn(`[loadPrintLookupMaps][接口选择器(${item.field}) 加载选项失败]`, e)
        }
      })
  )

  return {
    apiSelectOptionsMap,
    areaMap: flattenAreaTree(areaList as AreaNode[]),
    deptMap: new Map((deptList ?? []).map((item) => [String(item.id), item.name] as const)),
    userMap: new Map(
      (userList ?? []).map((item) => [String(item.id), item.nickname ?? item.username] as const)
    )
  } satisfies PrintLookupMaps
}

/**
 * 接口选择器的配置：未设置的属性，使用组件的默认值。
 *
 * @param rule - 校验规则
 * @returns 接口选择器的配置：未设置的属性，使用组件的默认值
 * @since 1.0.0
 */
const getApiSelectProps = (rule: FormFieldRule): Record<string, any> => {
  return {
    method: 'GET',
    labelField: 'label',
    valueField: 'value',
    remoteField: 'label',
    ...rule.props
  }
}

/**
 * 接口选择器的选项缓存 key：相同配置的接口选择器，只请求一次。
 *
 * @param rule - 校验规则
 * @returns 接口选择器的选项缓存 key：相同配置的接口选择器，只请求一次
 * @since 1.0.0
 */
const getApiSelectKey = (rule: FormFieldRule) => {
  return JSON.stringify(getApiSelectProps(rule))
}

/**
 * 格式化打印字段。
 *
 * @param rule - 校验规则
 * @param value - 当前取值
 * @param lookupMaps - 编号到显示文本的映射
 * @since 1.0.0
 */
const formatPrintField = async (
  rule: FormFieldRule,
  value: unknown,
  lookupMaps: PrintLookupMaps
): Promise<string> => {
  if (isPrintGroup(rule)) return formatSubFormField(rule, value, lookupMaps)
  const type = String(rule.type ?? '')

  switch (type) {
    case 'ApiSelect':
      // 未匹配到选项时（例如远程搜索、分页接口未返回该值），打印原值
      return mapValuesWithOptions(value, lookupMaps.apiSelectOptionsMap.get(getApiSelectKey(rule)))
    case 'AreaSelect': {
      const separator = String(getRuleProp(rule, 'separator') || '/')
      return mapValueWithLabelMap(value, lookupMaps.areaMap, separator)
    }
    case 'cascader':
    case 'checkbox':
    case 'radio':
    case 'select':
    case 'treeSelect': {
      const options = getRuleProp(rule, 'options')
      return Array.isArray(options) && options.length > 0
        ? mapValuesWithOptions(value, options as FormFieldOption[])
        : formatPrimitiveValue(value)
    }
    case 'date':
    case 'DatePicker':
    case 'datePicker':
    case 'daterange':
    case 'datetime':
    case 'datetimerange':
    case 'month':
    case 'monthrange':
    case 'RangePicker':
    case 'rangePicker':
    case 'TimePicker':
    case 'timePicker':
    case 'TimeRangePicker':
    case 'timeRangePicker':
      return formatDateValue(value)
    case 'DeptSelect': {
      if (String(getRuleProp(rule, 'returnType')) === 'name') {
        return formatPrimitiveValue(value)
      }
      return mapValueWithLabelMap(value, lookupMaps.deptMap)
    }
    case 'DictSelect': {
      const dictType = getRuleProp(rule, 'dictType')
      if (typeof dictType !== 'string' || !dictType) {
        return formatPrimitiveValue(value)
      }
      // 打印按原始编码匹配，历史表单的字段类型可能已经调整。
      return mapValuesWithOptions(value, getDictOptions(dictType, true))
    }
    case 'FileUpload':
    case 'UploadFile':
      return renderFileListHtml(value)
    case 'IframeComponent': {
      const propsObj = rule.props
      const propsUrl = isPrintableRecord(propsObj)
        ? String(getRecordValue(propsObj, 'url') ?? '')
        : ''
      const iframeUrl = isEmptyValue(value) ? propsUrl : String(value ?? '')
      return iframeUrl ? createFileLinkHtml(iframeUrl) : ''
    }
    case 'ImagesUpload':
    case 'ImageUpload':
    case 'UploadImg':
    case 'UploadImgs':
      return renderImageListHtml(value)
    case 'switch': {
      if (isEmptyValue(value)) return '否'
      const checkedVal = getRuleProp(rule, 'checkedValue') ?? getRuleProp(rule, 'activeValue')
      const isChecked =
        checkedVal !== undefined && checkedVal !== null ? value === checkedVal : Boolean(value)
      return isChecked ? '是' : '否'
    }
    case 'Editor':
    case 'Tinymce':
      return isEmptyValue(value) ? '' : String(value)
    case 'UserSelect': {
      if (String(getRuleProp(rule, 'returnType')) === 'name') {
        return formatPrimitiveValue(value)
      }
      return mapValueWithLabelMap(value, lookupMaps.userMap)
    }
    default:
      return formatPrimitiveValue(value)
  }
}

// subForm 保存单个对象，group 保存多行或指定列的值，两者都从 props.rule 读取子字段。
const isPrintGroup = (rule: FormFieldRule) => isSubForm(rule) || rule.type === 'subForm'

const getGroupColumn = (rule: FormFieldRule) =>
  rule.type === 'group' && typeof rule.props?.field === 'string' ? rule.props.field : ''

/** 单列分组存标量数组，普通子表按行保存对象。 */
const printRows = (rule: FormFieldRule, value: unknown): PrintableRecord[] => {
  const column = getGroupColumn(rule)
  return column
    ? toValueArray(value).map((item) => ({ [column]: item }))
    : toValueArray(value).filter(isPrintableRecord)
}

/** 子字段读取数据用本级键，递归检查权限时使用完整字段路径。 */
const getPrintSubFormFields = (rule: FormFieldRule, values: unknown[]) => {
  const parent = String(rule.field ?? '')
  const singleColumn = getGroupColumn(rule)
  const config = rule.type === 'subForm' ? { ...rule, type: 'group' } : rule
  const rows = values.flatMap((value) => printRows(rule, value))
  const submitted = (key: string) =>
    rows.some((row) => Object.prototype.hasOwnProperty.call(row, key))
  return parseSubFormFields(config, submitted).flatMap((column) => {
    if (singleColumn && column.field !== singleColumn) return []
    const path = getSubFieldPermissionField(parent, column.field)
    const permission = getSubFieldPermission(
      fieldsPermission.value?.[parent],
      fieldsPermission.value?.[path]
    )
    if (permission === FieldPermissionType.NONE) return []
    const child = { ...column.rule, field: path }
    const childValues = rows.map((row) => row[column.field])
    if (isSubFormFieldsHidden(child, childValues)) return []
    return [{ ...column, rule: child, values: childValues }]
  })
}

const isSubFormFieldsHidden = (rule: FormFieldRule, values: unknown[]): boolean =>
  isPrintGroup(rule) && getPrintSubFormFields(rule, values).length === 0

/** 只为可见叶子字段加载用户、部门和远程选项。 */
const collectPrintFields = (rule: FormFieldRule, values: unknown[]): FormFieldRule[] => {
  if (fieldsPermission.value?.[String(rule.field ?? '')] === FieldPermissionType.NONE) return []
  return isPrintGroup(rule)
    ? getPrintSubFormFields(rule, values).flatMap((column) =>
        collectPrintFields(column.rule, column.values)
      )
    : [rule]
}

/**
 * 子表单（表格表单、子表单）：按子字段权限打印成表格，隐藏的子字段不打印。
 *
 * @param rule - 校验规则
 * @param value - 当前取值
 * @param lookupMaps - 编号到显示文本的映射
 * @returns 转换后的值
 * @since 1.0.0
 */
const formatSubFormField = async (
  rule: FormFieldRule,
  value: unknown,
  lookupMaps: PrintLookupMaps
) => {
  const columns = getPrintSubFormFields(rule, [value])
  const rows = printRows(rule, value)
  if (columns.length === 0 || rows.length === 0) {
    return ''
  }
  const tableEl = document.createElement('table')
  tableEl.setAttribute('border', '1')
  tableEl.setAttribute('style', 'width:100%;border-collapse:collapse;')
  const headTr = document.createElement('tr')
  columns.forEach((column) => {
    const th = document.createElement('th')
    th.setAttribute('style', 'padding:5px;')
    th.textContent = column.title
    headTr.appendChild(th)
  })
  tableEl.appendChild(headTr)
  for (const row of rows) {
    const tr = document.createElement('tr')
    for (const column of columns) {
      const td = document.createElement('td')
      td.setAttribute('style', 'padding:5px;')
      td.innerHTML = await formatPrintCell(row, column.field, (value) =>
        formatPrintField(column.rule, value, lookupMaps)
      )
      tr.appendChild(td)
    }
    tableEl.appendChild(tr)
  }
  return tableEl.outerHTML
}

/**
 * 初始化打印数据映射表。
 *
 * @since 1.0.0
 */
const initPrintMetadata = () => {
  if (!printData.value) return

  printMetadata.value['startUser'] = printData.value.processInstance.startUser?.nickname || ''
  printMetadata.value['startUserDept'] = printData.value.processInstance.startUser?.deptName || ''
  printMetadata.value['processName'] = printData.value.processInstance.name
  printMetadata.value['processNum'] = String(printData.value.processInstance.id ?? '')
  printMetadata.value['startTime'] = formatDate(printData.value.processInstance.startTime)
  printMetadata.value['endTime'] = formatDate(printData.value.processInstance.endTime)
  printMetadata.value['processStatus'] = String(
    getDictLabel(DICT_TYPE.BPM_PROCESS_INSTANCE_STATUS, printData.value.processInstance.status) ??
      ''
  )
  printMetadata.value['printUser'] = userName.value
  printMetadata.value['printTime'] = printTime.value
}

/**
 * 获取打印模板HTML。
 *
 * @returns 打印模板HTML
 * @since 1.0.0
 */
const getPrintTemplateHTML = () => {
  if (!printData.value?.printTemplateHtml) return ''

  const parser = new DOMParser()
  const doc = parser.parseFromString(printData.value.printTemplateHtml, 'text/html')
  // table 添加border
  const tables = doc.querySelectorAll('table')
  tables.forEach((item) => {
    item.setAttribute('border', '1')
    item.setAttribute('style', (item.getAttribute('style') || '') + 'border-collapse:collapse;')
  })
  // 替换 mentions
  const mentions = doc.querySelectorAll('[data-w-e-type="mention"]')
  // 旧模板用 [表单] 标识业务字段。未标识的内置字段始终读取打开预览时的流程信息。
  const fields = new Map(formFields.value.map(({ id, html }) => [id, html]))
  mentions.forEach((item) => {
    const info = JSON.parse(decodeURIComponent(item.getAttribute('data-info') ?? '{}'))
    const name = item.getAttribute('data-value') ?? ''
    const formField =
      info.source === 'form' ||
      name.startsWith('[表单]') ||
      name.startsWith(encodeURIComponent('[表单]'))
    if (!formField && Object.prototype.hasOwnProperty.call(printMetadata.value, info.id)) {
      item.textContent = printMetadata.value[info.id]
    } else {
      item.innerHTML = fields.get(info.id) ?? ''
    }
  })
  // 替换流程记录
  const processRecords = doc.querySelectorAll('[data-w-e-type="process-record"]')
  const processRecordTable: Element = document.createElement('table')
  if (processRecords.length > 0) {
    // 构建流程记录html
    processRecordTable.setAttribute('border', '1')
    processRecordTable.setAttribute('style', 'width:100%;border-collapse:collapse;')
    const headTr = document.createElement('tr')
    const headTd = document.createElement('td')
    headTd.setAttribute('colspan', '2')
    headTd.setAttribute('width', 'auto')
    headTd.setAttribute('style', 'text-align: center;')
    headTd.textContent = '流程节点'
    headTr.appendChild(headTd)
    processRecordTable.appendChild(headTr)
    printData.value.tasks.forEach((item) => {
      const tr = document.createElement('tr')
      const td1 = document.createElement('td')
      td1.textContent = item.name
      const td2 = document.createElement('td')
      td2.textContent = item.description
      tr.appendChild(td1)
      tr.appendChild(td2)
      processRecordTable.appendChild(tr)
    })
  }
  processRecords.forEach((item) => {
    item.innerHTML = processRecordTable.outerHTML
  })
  // 返回 html
  return doc.body.innerHTML
}

const printObj = ref({
  id: 'printDivTag',
  popTitle: '&nbsp',
  extraCss: '/print.css',
  extraHead: '',
  zIndex: 20003
})
</script>

<template>
  <el-dialog v-loading="loading" v-model="visible" :show-close="false">
    <div v-if="visible && printData" id="printDivTag" style="word-break: break-all">
      <div v-if="printData.printTemplateEnable" v-html="getPrintTemplateHTML()"></div>
      <div v-else>
        <h2 class="text-center">{{ printData.processInstance.name }}</h2>
        <div class="text-right text-15px">{{ '打印人员: ' + userName }}</div>
        <div class="flex justify-between">
          <div class="text-15px">{{ '流程编号: ' + printData.processInstance.id }}</div>
          <div class="text-15px">{{ '打印时间: ' + printTime }}</div>
        </div>
        <table class="mt-20px w-100%" border="1" style="border-collapse: collapse">
          <tbody>
            <tr>
              <td class="p-5px w-25%">发起人</td>
              <td class="p-5px w-25%">{{ printData.processInstance.startUser.nickname }}</td>
              <td class="p-5px w-25%">发起时间</td>
              <td class="p-5px w-25%">{{ formatDate(printData.processInstance.startTime) }}</td>
            </tr>
            <tr>
              <td class="p-5px w-25%">所属部门</td>
              <td class="p-5px w-25%">{{ printData.processInstance.startUser.deptName }}</td>
              <td class="p-5px w-25%">流程状态</td>
              <td class="p-5px w-25%">
                {{ printMetadata.processStatus }}
              </td>
            </tr>
            <tr>
              <td class="p-5px w-100% text-center" colspan="4">
                <h4>表单内容</h4>
              </td>
            </tr>
            <tr v-for="item in formFields" :key="item.id">
              <td class="p-5px w-20%">
                {{ item.name }}
              </td>
              <td class="p-5px w-80%" colspan="3">
                <div v-html="item.html"></div>
              </td>
            </tr>
          </tbody>
        </table>
        <!-- 业务表单：独立成块渲染，不嵌入表格单元格，避免宽度与分页受限 -->
        <div v-if="BusinessFormComponent && formFields.length === 0" class="mt-20px">
          <component
            :is="BusinessFormComponent"
            :id="printData.processInstance.businessKey"
            :readonly="true"
            :print-mode="true"
          />
        </div>
        <table class="mt-20px w-100%" border="1" style="border-collapse: collapse">
          <tbody>
            <tr>
              <td class="p-5px w-100% text-center" colspan="4">
                <h4>流程节点</h4>
              </td>
            </tr>
            <tr v-for="item in printData.tasks" :key="item.id">
              <td class="p-5px w-20%">
                {{ item.name }}
              </td>
              <td class="p-5px w-80%" colspan="3">
                {{ item.description }}
                <div v-if="item.signPicUrl && item.signPicUrl.length > 0">
                  <img class="w-90px h-40px" :src="item.signPicUrl" alt="" />
                </div>
                <span v-else-if="item.signPicUnavailable">签名图片加载失败</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">取 消</el-button>
        <el-button type="primary" v-print="printObj"> 打 印</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style>
/* 修复打印只显示一页 */
@media print {
  @page {
    size: auto;
  }

  body,
  html,
  div {
    height: auto !important;
  }
}
</style>
