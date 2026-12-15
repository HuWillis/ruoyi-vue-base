<!-- 通用 Excel 导入弹窗：基础资料导入（创建/更新）与单据明细导入（解析回填）共用 -->
<template>
  <Dialog v-model="dialogVisible" :title="title" width="400">
    <el-upload
      ref="uploadRef"
      v-model:file-list="fileList"
      :action="uploadAction + '?updateSupport=' + updateSupport"
      :auto-upload="false"
      :disabled="formLoading"
      :headers="uploadHeaders"
      :limit="1"
      :on-error="submitFormError"
      :on-exceed="handleExceed"
      :on-success="submitFormSuccess"
      accept=".xlsx, .xls"
      drag
    >
      <Icon icon="ep:upload" />
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip text-center">
          <div v-if="showUpdateSupport" class="el-upload__tip">
            <el-checkbox v-model="updateSupport" />
            是否更新已经存在的{{ businessName }}数据
          </div>
          <span>仅允许导入 xls、xlsx 格式文件。</span>
          <el-link
            :underline="false"
            style="font-size: 12px; vertical-align: baseline"
            type="primary"
            @click="importTemplate"
          >
            下载模板
          </el-link>
        </div>
      </template>
    </el-upload>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import request from '@/config/axios'
import { getAccessToken, getTenantId } from '@/utils/auth'
import download from '@/utils/download'

defineOptions({ name: 'ExcelImportForm' })

const props = withDefaults(
  defineProps<{
    /**
     * 导入接口前缀，例如 /erp/product/product。
     *
     * @since 1.0.0
     */
    action: string
    /**
     * 弹窗标题。
     *
     * @since 1.0.0
     */
    title?: string
    /**
     * 业务名称，用于提示文案。
     *
     * @since 1.0.0
     */
    businessName?: string
    /**
     * 模板下载文件名。
     *
     * @since 1.0.0
     */
    templateFileName?: string
    /**
     * 是否展示「更新已存在数据」勾选框。
     *
     * @since 1.0.0
     */
    showUpdateSupport?: boolean
    /**
     * names：基础资料；rows：单据明细解析回填。
     *
     * @since 1.0.0
     */
    mode?: 'names' | 'rows'
  }>(),
  {
    title: '导入',
    businessName: '数据',
    templateFileName: '导入模板.xls',
    showUpdateSupport: true,
    mode: 'names'
  }
)
const emits = defineEmits(['success'])

const message = useMessage() // 消息弹窗

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 加载或提交表单时阻止重复操作。
 *
 * @since 1.0.0
 */
const formLoading = ref(false)
const uploadRef = ref()
/**
 * 上传 Header。
 *
 * @since 1.0.0
 */
const uploadHeaders = ref<any>()
/**
 * 文件列表。
 *
 * @since 1.0.0
 */
const fileList = ref<any[]>([])
/**
 * 是否更新已存在的数据。
 *
 * @since 1.0.0
 */
const updateSupport = ref(0)
const uploadAction = computed(
  () => import.meta.env.VITE_BASE_URL + import.meta.env.VITE_API_URL + props.action + '/import'
)

/**
 * 打开当前面板并准备展示数据。
 *
 * @since 1.0.0
 */
const open = () => {
  dialogVisible.value = true
  updateSupport.value = 0
  fileList.value = []
  resetForm()
}
defineExpose({ open })

/**
 * 校验并提交表单。
 *
 * @since 1.0.0
 */
const submitForm = async () => {
  if (fileList.value.length === 0) {
    message.error('请上传文件')
    return
  }
  uploadHeaders.value = {
    Authorization: 'Bearer ' + getAccessToken(),
    'tenant-id': getTenantId()
  }
  formLoading.value = true
  uploadRef.value!.submit()
}

/**
 * 拼接失败原因，最多展示 10 条，避免弹窗过大。
 *
 * @param failureNames - 失败名称列表
 * @returns 处理后的文本
 * @since 1.0.0
 */
const buildFailureText = (failureNames: Record<string, string>): string => {
  const keys = Object.keys(failureNames || {})
  if (keys.length === 0) {
    return ''
  }
  const items = keys.slice(0, 10).map((key) => `< ${key}: ${failureNames[key]} >`)
  return keys.length > 10 ? items.join('') + ' ...' : items.join('')
}

/**
 * 文件上传成功。
 *
 * @param response - 响应对象
 * @since 1.0.0
 */
const submitFormSuccess = (response: any) => {
  if (response.code !== 0) {
    message.error(response.msg)
    resetForm()
    return
  }
  const data = response.data || {}
  if (props.mode === 'rows') {
    // 单据明细导入：提示解析结果，并把明细行交给父组件回填
    const rows = data.rows || []
    const failureNames = data.failureNames || {}
    let text = '成功解析明细：' + rows.length + ' 条；'
    text += '失败数量：' + Object.keys(failureNames).length + ' 条;'
    text += buildFailureText(failureNames)
    message.alert(text)
    formLoading.value = false
    dialogVisible.value = false
    if (rows.length > 0) {
      emits('success', rows)
    }
    return
  }
  // 基础资料导入：创建 / 更新 / 失败
  const createNames: string[] = data.createNames || []
  const updateNames: string[] = data.updateNames || []
  const failureNames: Record<string, string> = data.failureNames || {}
  let text = '上传成功数量：' + createNames.length + ';'
  text += createNames.map((name) => `< ${name} >`).join('')
  text += '更新成功数量：' + updateNames.length + ';'
  text += updateNames.map((name) => `< ${name} >`).join('')
  text += '更新失败数量：' + Object.keys(failureNames).length + ';'
  text += buildFailureText(failureNames)
  message.alert(text)
  formLoading.value = false
  dialogVisible.value = false
  emits('success', data)
}

/**
 * 上传错误提示。
 *
 * @since 1.0.0
 */
const submitFormError = (): void => {
  message.error('上传失败，请您重新上传！')
  formLoading.value = false
}

/**
 * 恢复表单初始值并清除校验提示。
 *
 * @since 1.0.0
 */
const resetForm = async (): Promise<void> => {
  formLoading.value = false
  await nextTick()
  uploadRef.value?.clearFiles()
}

/**
 * 文件数超出提示。
 *
 * @since 1.0.0
 */
const handleExceed = (): void => {
  message.error('最多只能上传一个文件！')
}

/**
 * 下载模板。
 *
 * @since 1.0.0
 */
const importTemplate = async () => {
  const res = await request.download({ url: props.action + '/get-import-template' })
  download.excel(res, props.templateFileName)
}
</script>
