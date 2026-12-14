<template>
  <Dialog v-model="dialogVisible" title="用户导入" width="400">
    <el-upload
      ref="uploadRef"
      v-model:file-list="fileList"
      :action="importUrl + '?updateSupport=' + updateSupport"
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
          <div class="el-upload__tip">
            <el-checkbox v-model="updateSupport" :disabled="formLoading">
              按登录名称更新已有用户
            </el-checkbox>
          </div>
          <span>支持 .xls、.xlsx，部门编号请设为文本。</span>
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
      <el-button :disabled="formLoading" @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import { h } from 'vue'
import { ElMessageBox } from 'element-plus'
import * as UserApi from '@/api/system/user'
import { getAccessToken, getTenantId } from '@/utils/auth'
import download from '@/utils/download'

defineOptions({ name: 'SystemUserImportForm' })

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
const importUrl =
  import.meta.env.VITE_BASE_URL + import.meta.env.VITE_API_URL + '/system/user/import'
/**
 * 上传 Header 头。
 *
 * @since 1.0.0
 */
const uploadHeaders = ref()
/**
 * 文件列表。
 *
 * @since 1.0.0
 */
const fileList = ref([])
/**
 * 是否更新已经存在的用户数据。
 *
 * @since 1.0.0
 */
const updateSupport = ref(false)

/**
 * 打开当前面板并准备展示数据。
 *
 * @since 1.0.0
 */
const open = () => {
  dialogVisible.value = true
  updateSupport.value = false
  fileList.value = []
  resetForm()
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/**
 * 校验并提交表单。
 *
 * @since 1.0.0
 */
const submitForm = async () => {
  if (formLoading.value) return
  if (!fileList.value.length) {
    message.error('请上传文件')
    return
  }
  // 提交请求
  uploadHeaders.value = {
    Authorization: 'Bearer ' + getAccessToken(),
    'tenant-id': getTenantId()
  }
  formLoading.value = true
  uploadRef.value!.submit()
}

/**
 * 文件上传成功。
 *
 * @since 1.0.0
 */
const emits = defineEmits(['success'])
/**
 * 提交表单成功。
 *
 * @param response - 响应对象
 * @since 1.0.0
 */
const submitFormSuccess = (response: any) => {
  if (response.code !== 0) {
    message.error(response.msg || '导入失败，请检查文件后重试')
    resetForm()
    return
  }
  const { createUsernames, updateUsernames, failureUsernames } = response.data
  const failures = Object.entries(failureUsernames)
  const summary = `新增 ${createUsernames.length} 人，更新 ${updateUsernames.length} 人，失败 ${failures.length} 人`
  if (failures.length) {
    ElMessageBox.alert(
      h('div', [
        h('p', summary),
        h(
          'ul',
          { style: { maxHeight: '40vh', overflow: 'auto', paddingLeft: '18px' } },
          failures.map(([name, reason]) => h('li', `${name}：${reason}`))
        )
      ]),
      '用户导入结果',
      { type: 'warning' }
    )
  } else {
    message.success(summary)
  }
  resetForm()
  if (createUsernames.length || updateUsernames.length) {
    dialogVisible.value = false
    emits('success')
  }
}

/**
 * 上传错误提示。
 *
 * @since 1.0.0
 */
const submitFormError = (): void => {
  message.error('上传失败，请您重新上传！')
  resetForm()
}

/**
 * 恢复表单初始值并清除校验提示。
 *
 * @since 1.0.0
 */
const resetForm = async (): Promise<void> => {
  // 重置上传状态和文件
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
 * 下载模板操作。
 *
 * @since 1.0.0
 */
const importTemplate = async () => {
  const res = await UserApi.importUserTemplate()
  download.excel(res, '用户导入模板.xlsx')
}
</script>
