<template>
  <div class="upload-box" :style="uploadStyle">
    <el-upload
      v-model:file-list="fileList"
      :accept="fileType.join(',')"
      :action="uploadUrl"
      :before-upload="beforeUpload"
      :class="['upload', drag ? 'no-border' : '']"
      :disabled="disabled"
      :drag="drag"
      :http-request="httpRequest"
      :limit="limit"
      :multiple="true"
      :on-error="uploadError"
      :on-exceed="handleExceed"
      :on-success="uploadSuccess"
      list-type="picture-card"
    >
      <div class="upload-empty">
        <slot name="empty">
          <Icon icon="ep:plus" />
          <!-- <span>请上传图片</span> -->
        </slot>
      </div>
      <template #file="{ file }">
        <img :src="displayUrl(file.url)" class="upload-image" />
        <div class="upload-handle" @click.stop>
          <div class="handle-icon" @click="imagePreview(displayUrl(file.url))">
            <Icon icon="ep:zoom-in" />
            <span>查看</span>
          </div>
          <div v-if="!disabled" class="handle-icon" @click="handleRemove(file)">
            <Icon icon="ep:delete" />
            <span>删除</span>
          </div>
        </div>
      </template>
    </el-upload>
    <div class="el-upload__tip">
      <slot name="tip"></slot>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { useTenantFile } from '@/hooks/web/useTenantFile'
import type { UploadFile, UploadProps, UploadUserFile } from 'element-plus'
import { ElNotification } from 'element-plus'
import { createImageViewer } from '@/components/ImageViewer'

import type { PropType } from 'vue'
import { useUpload } from '@/components/UploadFile/src/useUpload'

defineOptions({ name: 'UploadImgs' })

const message = useMessage() // 消息弹窗
/**
 * 打开图片预览。
 *
 * @param imgUrl - img地址
 * @since 1.0.0
 */
const imagePreview = (imgUrl: string) => {
  createImageViewer({
    zIndex: 9999999,
    urlList: [imgUrl]
  })
}

/**
 * 允许处理的文件类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type FileTypes =
  | 'image/apng'
  | 'image/bmp'
  | 'image/gif'
  | 'image/jpeg'
  | 'image/pjpeg'
  | 'image/png'
  | 'image/svg+xml'
  | 'image/tiff'
  | 'image/webp'
  | 'image/x-icon'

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
   * 是否支持拖拽上传，可选（默认为 true）
   *
   * @since 1.0.0
   */
  drag: { type: Boolean, default: true },
  /**
   * 是否禁用上传组件，可选（默认为 false）
   *
   * @since 1.0.0
   */
  disabled: { type: Boolean, default: false },
  /**
   * 最大图片上传数，可选（默认为 5张）
   *
   * @since 1.0.0
   */
  limit: { type: Number, default: 5 },
  /**
   * 图片大小限制，可选（默认为 5M）
   *
   * @since 1.0.0
   */
  fileSize: { type: Number, default: 5 },
  /**
   * 图片类型限制，可选（默认为 ["image/jpeg", "image/png", "image/gif"]）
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
    default: () => ['image/jpeg', 'image/png', 'image/gif']
  },
  /**
   * 组件高度，可选（默认为 150px）
   *
   * @since 1.0.0
   */
  height: { type: String, default: '150px' },
  /**
   * 组件宽度，可选（默认为 150px）
   *
   * @since 1.0.0
   */
  width: { type: String, default: '150px' },
  /**
   * 组件边框圆角，可选（默认为 8px）
   *
   * @since 1.0.0
   */
  borderradius: { type: String, default: '8px' },
  /**
   * 上传目录，可选（默认为 undefined）
   *
   * @since 1.0.0
   */
  directory: { type: String }
})

const uploadStyle = computed(() => ({
  '--upload-width': props.width,
  '--upload-height': props.height,
  '--upload-border-radius': props.borderradius
}))

const { uploadUrl, httpRequest } = useUpload(props.directory)

const fileList = ref<UploadUserFile[]>([])
const displayUrl = useTenantFile(() => fileList.value.map((file) => file.url))
let emittedModelValue: string[] | undefined // 区分自身回写与切换表单后的外部重置
/**
 * 执行前准备文件上传设置。
 *
 * @param rawFile - 上传的文件
 * @returns 执行前准备文件上传设置的结果
 * @since 1.0.0
 */
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const imgSize = rawFile.size / 1024 / 1024 < props.fileSize
  const imgType = props.fileType
  const isValidType = imgType.includes(rawFile.type as FileTypes)
  const isValidSize = imgSize

  if (!isValidType)
    ElNotification({
      title: '温馨提示',
      message: '上传图片不符合所需的格式！',
      type: 'warning'
    })
  if (!isValidSize)
    ElNotification({
      title: '温馨提示',
      message: `上传图片大小不能超过 ${props.fileSize}M！`,
      type: 'warning'
    })

  return isValidType && isValidSize
}

/**
 * 图片上传成功。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface UploadEmits {
  (e: 'update:modelValue', value: string[]): void
}

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<UploadEmits>()
/**
 * 上传操作成功的通知事件。
 *
 * @param res - 返回的数据
 * @param uploadFile - 待上传的文件
 * @since 1.0.0
 */
const uploadSuccess: UploadProps['onSuccess'] = (res: any, uploadFile): void => {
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
  fileList.value[index] = {
    ...fileList.value[index],
    name: response.data,
    url: response.data,
    status: 'success'
  }
  message.success('上传成功')
  emitUpdateModelValue()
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
    fileList.value.push(
      ...(val as string[]).map((url) => ({ name: url.substring(url.lastIndexOf('/') + 1), url }))
    )
  },
  { immediate: true, deep: true }
)
/**
 * 发送图片链接列表更新。
 *
 * @since 1.0.0
 */
const emitUpdateModelValue = () => {
  emittedModelValue = fileList.value
    .filter((file) => !file.status || file.status === 'success')
    .map((file) => file.url!)
  emit('update:modelValue', emittedModelValue)
}
/**
 * 删除图片。
 *
 * @param uploadFile - 待上传的文件
 * @since 1.0.0
 */
const handleRemove = (uploadFile: UploadFile) => {
  fileList.value = fileList.value.filter(
    (item) => item.url !== uploadFile.url || item.name !== uploadFile.name
  )
  emitUpdateModelValue()
}

/**
 * 图片上传错误提示。
 *
 * @since 1.0.0
 */
const uploadError = () => {
  ElNotification({
    title: '温馨提示',
    message: '图片上传失败，请您重新上传！',
    type: 'error'
  })
}

/**
 * 文件数超出提示。
 *
 * @since 1.0.0
 */
const handleExceed = () => {
  ElNotification({
    title: '温馨提示',
    message: `当前最多只能上传 ${props.limit} 张图片，请移除后上传！`,
    type: 'warning'
  })
}
</script>

<style lang="scss" scoped>
.is-error {
  .upload {
    :deep(.el-upload--picture-card),
    :deep(.el-upload-dragger) {
      border: 1px dashed var(--el-color-danger) !important;

      &:hover {
        border-color: var(--el-color-primary) !important;
      }
    }
  }
}

:deep(.disabled) {
  .el-upload--picture-card,
  .el-upload-dragger {
    cursor: not-allowed;
    background: var(--el-disabled-bg-color) !important;
    border: 1px dashed var(--el-border-color-darker);

    &:hover {
      border-color: var(--el-border-color-darker) !important;
    }
  }
}

.upload-box {
  .no-border {
    :deep(.el-upload--picture-card) {
      border: none !important;
    }
  }

  :deep(.upload) {
    .el-upload-dragger {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      height: 100%;
      padding: 0;
      overflow: hidden;
      border: 1px dashed var(--el-border-color-darker);
      border-radius: var(--upload-border-radius);

      &:hover {
        border: 1px dashed var(--el-color-primary);
      }
    }

    .el-upload-dragger.is-dragover {
      background-color: var(--el-color-primary-light-9);
      border: 2px dashed var(--el-color-primary) !important;
    }

    .el-upload-list__item,
    .el-upload--picture-card {
      width: var(--upload-width);
      height: var(--upload-height);
      background-color: transparent;
      border-radius: var(--upload-border-radius);
    }

    .upload-image {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }

    .upload-handle {
      position: absolute;
      top: 0;
      right: 0;
      display: flex;
      width: 100%;
      height: 100%;
      cursor: pointer;
      background: rgb(0 0 0 / 60%);
      opacity: 0;
      box-sizing: border-box;
      transition: var(--el-transition-duration-fast);
      align-items: center;
      justify-content: center;

      .handle-icon {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 0 6%;
        color: aliceblue;

        .el-icon {
          margin-bottom: 15%;
          font-size: 140%;
        }

        span {
          font-size: 100%;
        }
      }
    }

    .el-upload-list__item {
      &:hover {
        .upload-handle {
          opacity: 1;
        }
      }
    }

    .upload-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      font-size: 12px;
      line-height: 30px;
      color: var(--el-color-info);

      .el-icon {
        font-size: 28px;
        color: var(--el-text-color-secondary);
      }
    }
  }

  .el-upload__tip {
    line-height: 15px;
    text-align: center;
  }
}
</style>
