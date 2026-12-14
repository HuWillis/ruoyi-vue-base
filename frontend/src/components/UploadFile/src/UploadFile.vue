<template>
  <div v-if="!disabled" class="upload-file">
    <el-upload
      ref="uploadRef"
      v-model:file-list="fileList"
      :action="uploadUrl"
      :auto-upload="autoUpload"
      :before-upload="beforeUpload"
      :disabled="disabled"
      :drag="drag"
      :http-request="httpRequest"
      :limit="props.limit"
      :multiple="props.limit > 1"
      :on-error="excelUploadError"
      :on-exceed="handleExceed"
      :on-preview="handlePreview"
      :on-remove="handleRemove"
      :on-success="handleFileSuccess"
      :show-file-list="true"
      class="upload-file-uploader"
      name="file"
    >
      <el-button type="primary">
        <Icon icon="ep:upload-filled" />
        选取文件
      </el-button>
      <template v-if="isShowTip" #tip>
        <div style="font-size: 8px">
          大小不超过 <b style="color: #f56c6c">{{ fileSize }}MB</b>
        </div>
        <div v-if="fileType.length" style="font-size: 8px">
          格式为 <b style="color: #f56c6c">{{ fileType.join('/') }}</b> 的文件
        </div>
      </template>
      <template #file="row">
        <div class="flex items-center">
          <span>{{ row.file.name }}</span>
          <div class="ml-10px">
            <el-link
              :href="row.file.url"
              @click="downloadTenantFile($event, row.file)"
              :underline="false"
              download
              target="_blank"
              type="primary"
            >
              下载
            </el-link>
          </div>
          <div class="ml-10px">
            <el-button link type="danger" @click="handleRemove(row.file)"> 删除</el-button>
          </div>
        </div>
      </template>
    </el-upload>
  </div>

  <!-- 上传操作禁用时 -->
  <div v-if="disabled" class="upload-file">
    <div v-for="(file, index) in fileList" :key="index" class="flex items-center file-list-item">
      <span>{{ file.name }}</span>
      <div class="ml-10px">
        <el-link
          :href="file.url"
          @click="downloadTenantFile($event, file)"
          :underline="false"
          download
          target="_blank"
          type="primary"
        >
          下载
        </el-link>
      </div>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { downloadTenantFile } from '@/hooks/web/useTenantFile'
import type { PropType } from 'vue'
import type { UploadProps, UploadRawFile, UploadUserFile } from 'element-plus'
import { isString } from '@/utils/is'
import { getFileNameFromUrl } from '@/utils/file'
import { useUpload } from '@/components/UploadFile/src/useUpload'
import { UploadFile } from 'element-plus/es/components/upload/src/upload'

defineOptions({ name: 'UploadFile' })

const message = useMessage() // 消息弹窗
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue', 'update:fileSize'])

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue: { type: [String, Array] as PropType<string | string[]>, required: true },
  /**
   * 文件类型，空数组表示不限制格式。
   *
   * @since 1.0.0
   */
  fileType: {
    type: Array,
    /**
     * 为 fileType 提供未传入属性时的默认值。
     *
     * @returns 未指定 fileType 时使用的值
     * @since 1.0.0
     */
    default: () => ['doc', 'xls', 'ppt', 'txt', 'pdf']
  },
  /**
   * 大小限制(MB)
   *
   * @since 1.0.0
   */
  fileSize: { type: Number, default: 5 },
  /**
   * 数量限制。
   *
   * @since 1.0.0
   */
  limit: { type: Number, default: 5 },
  /**
   * 自动上传。
   *
   * @since 1.0.0
   */
  autoUpload: { type: Boolean, default: true },
  /**
   * 拖拽上传。
   *
   * @since 1.0.0
   */
  drag: { type: Boolean, default: false },
  /**
   * 是否显示提示。
   *
   * @since 1.0.0
   */
  isShowTip: { type: Boolean, default: true },
  /**
   * 是否禁用上传组件，可选（默认为 false）
   *
   * @since 1.0.0
   */
  disabled: { type: Boolean, default: false },
  /**
   * 上传目录，可选（默认为 undefined）
   *
   * @since 1.0.0
   */
  directory: { type: String }
})

/**
 * ========== 上传相关 ==========。
 *
 * @since 1.0.0
 */
const fileList = ref<UploadUserFile[]>([])
let emittedModelValue: string | string[] | undefined // 区分自身回写与切换表单后的外部重置

const { uploadUrl, httpRequest } = useUpload(props.directory)

/**
 * 移除校验未通过的待上传文件。
 *
 * @param file - 文件对象
 * @since 1.0.0
 */
const removeRejectedFile = (file: UploadRawFile) => {
  const index = fileList.value.findIndex((item) => item.uid === file.uid)
  if (index > -1) {
    fileList.value.splice(index, 1)
  }
}

/**
 * 文件上传之前判断。
 *
 * @param file - 文件对象
 * @returns 条件满足时返回 true，否则返回 false
 * @since 1.0.0
 */
const beforeUpload: UploadProps['beforeUpload'] = (file: UploadRawFile) => {
  if (fileList.value.length >= props.limit) {
    message.error(`上传文件数量不能超过${props.limit}个!`)
    removeRejectedFile(file)
    return false
  }
  let fileExtension = ''
  if (file.name.lastIndexOf('.') > -1) {
    fileExtension = file.name.slice(file.name.lastIndexOf('.') + 1)
  }
  const isAllowedType =
    props.fileType.length === 0 ||
    props.fileType.some((type: string) => {
      if (file.type.indexOf(type) > -1) return true
      return !!(fileExtension && fileExtension.indexOf(type) > -1)
    })
  const isLimit = file.size < props.fileSize * 1024 * 1024
  if (!isAllowedType) {
    message.error(`文件格式不正确, 请上传${props.fileType.join('/')}格式!`)
    removeRejectedFile(file)
    return false
  }
  if (!isLimit) {
    message.error(`上传文件大小不能超过${props.fileSize}MB!`)
    removeRejectedFile(file)
    return false
  }
  message.success('正在上传文件，请稍候...')
  return true
}
// 处理上传的文件发生变化
// const handleFileChange = (uploadFile: UploadFile): void => {
//   uploadRef.value.data.path = uploadFile.name
// }
/**
 * 文件上传成功。
 *
 * @param res - 返回的数据
 * @param uploadFile - 待上传的文件
 * @since 1.0.0
 */
const handleFileSuccess: UploadProps['onSuccess'] = (res: any, uploadFile): void => {
  // 按上传文件定位；表单切换或文件删除后到达的旧回调不能写入新列表。
  const index = fileList.value.findIndex((item) => item.uid === uploadFile.uid)
  if (index < 0) {
    return
  }
  const response = res as {
    /**
     * 当前数据项。
     *
     * @since 1.0.0
     */
    data: string
  }
  const fileSize = uploadFile.raw?.size
  fileList.value[index] = {
    ...fileList.value[index],
    name: uploadFile.name || getFileNameFromUrl(response.data),
    url: response.data,
    status: 'success'
  }
  message.success('上传成功')
  emitUpdateModelValue()
  emit('update:fileSize', fileSize)
}
/**
 * 文件数超出提示。
 *
 * @since 1.0.0
 */
const handleExceed: UploadProps['onExceed'] = (): void => {
  message.error(`上传文件数量不能超过${props.limit}个!`)
}
/**
 * 上传错误提示。
 *
 * @since 1.0.0
 */
const excelUploadError: UploadProps['onError'] = (): void => {
  message.error('导入数据失败，请您重新上传！')
}
/**
 * 删除上传文件。
 *
 * @param file - 文件对象
 * @since 1.0.0
 */
const handleRemove = (file: UploadFile) => {
  const index = fileList.value.findIndex((item) => item.uid === file.uid)
  if (index > -1) {
    fileList.value.splice(index, 1)
    emitUpdateModelValue()
    emit('update:fileSize', undefined)
  }
}
/**
 * 预览选中的文件。
 *
 * @param uploadFile - 待上传的文件
 * @since 1.0.0
 */
const handlePreview: UploadProps['onPreview'] = (uploadFile) => {
  console.log(uploadFile)
}

// 监听模型绑定值变动
watch(
  () => props.modelValue,
  (val: string | string[]) => {
    if (toRaw(val) === emittedModelValue) {
      emittedModelValue = undefined
      return // 保留同一批次尚未完成的上传文件
    }
    emittedModelValue = undefined
    if (!val) {
      fileList.value = [] // fix：处理掉缓存，表单重置后上传组件的内容并没有重置
      return
    }

    fileList.value = [] // 保障数据为空
    // 情况1：字符串
    if (isString(val)) {
      fileList.value.push(...val.split(',').map((url) => ({ name: getFileNameFromUrl(url), url })))
      return
    }
    // 情况2：数组
    fileList.value.push(...(val as string[]).map((url) => ({ name: getFileNameFromUrl(url), url })))
  },
  { immediate: true, deep: true }
)
/**
 * 发送文件链接列表更新。
 *
 * @since 1.0.0
 */
const emitUpdateModelValue = () => {
  // 情况1：数组结果
  let result: string | string[] = fileList.value
    .filter((file) => !file.status || file.status === 'success')
    .map((file) => file.url!)
  // 情况2：逗号分隔的字符串
  if (props.limit === 1 || isString(props.modelValue)) {
    result = result.join(',')
  }
  emittedModelValue = result
  emit('update:modelValue', result)
}
</script>
<style lang="scss" scoped>
.upload-file-uploader {
  margin-bottom: 5px;
}

:deep(.upload-file-list .el-upload-list__item) {
  position: relative;
  margin-bottom: 10px;
  line-height: 2;
  border: 1px solid #e4e7ed;
}

:deep(.el-upload-list__item-file-name) {
  max-width: 250px;
}

:deep(.upload-file-list .ele-upload-list__item-content) {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: inherit;
}

:deep(.ele-upload-list__item-content-action .el-link) {
  margin-right: 10px;
}

.file-list-item {
  border: 1px dashed var(--el-border-color-darker);
  border-radius: 8px;
}
</style>
