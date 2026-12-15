<template>
  <div class="upload-box" :style="uploadStyle">
    <el-upload
      :id="uuid"
      :accept="fileType.join(',')"
      :action="uploadUrl"
      :before-upload="beforeUpload"
      :class="['upload', drag ? 'no-border' : '']"
      :disabled="disabled"
      :drag="drag"
      :http-request="httpRequest"
      :multiple="false"
      :on-error="uploadError"
      :on-success="uploadSuccess"
      :show-file-list="false"
    >
      <template v-if="modelValue">
        <img :src="displayUrl(modelValue)" class="upload-image" />
        <div class="upload-handle" @click.stop>
          <div v-if="!disabled" class="handle-icon" @click="editImg">
            <Icon icon="ep:edit" />
            <span v-if="showBtnText">{{ t('action.edit') }}</span>
          </div>
          <div class="handle-icon" @click="imagePreview(displayUrl(modelValue))">
            <Icon icon="ep:zoom-in" />
            <span v-if="showBtnText">{{ t('action.detail') }}</span>
          </div>
          <div v-if="showDelete && !disabled" class="handle-icon" @click="deleteImg">
            <Icon icon="ep:delete" />
            <span v-if="showBtnText">{{ t('action.del') }}</span>
          </div>
        </div>
      </template>
      <template v-else>
        <div class="upload-empty">
          <slot name="empty">
            <Icon icon="ep:plus" />
            <!-- <span>请上传图片</span> -->
          </slot>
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
import type { UploadProps } from 'element-plus'

import { generateUUID } from '@/utils'
import { createImageViewer } from '@/components/ImageViewer'
import { useUpload } from '@/components/UploadFile/src/useUpload'

defineOptions({ name: 'UploadImg' })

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
  modelValue: { type: String, default: '' },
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
   * 是否显示删除按钮。
   *
   * @since 1.0.0
   */
  showDelete: { type: Boolean, default: true },
  /**
   * 是否显示按钮文字。
   *
   * @since 1.0.0
   */
  showBtnText: { type: Boolean, default: true },
  /**
   * 上传目录，可选（默认为 undefined）
   *
   * @since 1.0.0
   */
  directory: { type: String }
})

const displayUrl = useTenantFile(() => [props.modelValue])
const uploadStyle = computed(() => ({
  '--upload-width': props.width,
  '--upload-height': props.height,
  '--upload-border-radius': props.borderradius
}))

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗
/**
 * 为组件生成唯一标识。
 *
 * @since 1.0.0
 */
const uuid = ref('id-' + generateUUID())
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
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue'])

/**
 * 向父组件发送 update:modelValue 事件。
 *
 * @since 1.0.0
 */
const deleteImg = () => {
  emit('update:modelValue', '')
}

const { uploadUrl, httpRequest } = useUpload(props.directory)

/**
 * 编辑当前图片。
 *
 * @since 1.0.0
 */
const editImg = () => {
  const dom = document.querySelector(`#${uuid.value} .el-upload__input`)
  dom && dom.dispatchEvent(new MouseEvent('click'))
}

/**
 * 执行前准备文件上传设置。
 *
 * @param rawFile - raw文件
 * @returns 执行前准备文件上传设置的结果
 * @since 1.0.0
 */
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const imgSize = rawFile.size / 1024 / 1024 < props.fileSize
  const imgType = props.fileType
  if (!imgType.includes(rawFile.type as FileTypes))
    message.notifyWarning('上传图片不符合所需的格式！')
  if (!imgSize) message.notifyWarning(`上传图片大小不能超过 ${props.fileSize}M！`)
  return imgType.includes(rawFile.type as FileTypes) && imgSize
}

/**
 * 图片上传成功提示。
 *
 * @param res - 返回的数据
 * @since 1.0.0
 */
const uploadSuccess: UploadProps['onSuccess'] = (res: any): void => {
  message.success('上传成功')
  emit('update:modelValue', res.data)
}

/**
 * 图片上传错误提示。
 *
 * @since 1.0.0
 */
const uploadError = () => {
  message.notifyError('图片上传失败，请您重新上传！')
}
</script>
<style lang="scss" scoped>
.is-error {
  .upload {
    :deep(.el-upload),
    :deep(.el-upload-dragger) {
      border: 1px dashed var(--el-color-danger) !important;

      &:hover {
        border-color: var(--el-color-primary) !important;
      }
    }
  }
}

:deep(.disabled) {
  .el-upload,
  .el-upload-dragger {
    cursor: not-allowed !important;
    background: var(--el-disabled-bg-color);
    border: 1px dashed var(--el-border-color-darker) !important;

    &:hover {
      border: 1px dashed var(--el-border-color-darker) !important;
    }
  }
}

.upload-box {
  .no-border {
    :deep(.el-upload) {
      border: none !important;
    }
  }

  :deep(.upload) {
    .el-upload {
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      width: var(--upload-width);
      height: var(--upload-height);
      overflow: hidden;
      border: 1px dashed var(--el-border-color-darker);
      border-radius: var(--upload-border-radius);
      transition: var(--el-transition-duration-fast);

      &:hover {
        border-color: var(--el-color-primary);

        .upload-handle {
          opacity: 1;
        }
      }

      .el-upload-dragger {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 100%;
        height: 100%;
        padding: 0;
        overflow: hidden;
        background-color: transparent;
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

      .upload-image {
        width: 100%;
        height: 100%;
        object-fit: contain;
      }

      .upload-empty {
        position: relative;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        line-height: 30px;
        color: var(--el-color-info);

        .el-icon {
          font-size: 28px;
          color: var(--el-text-color-secondary);
        }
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
            margin-bottom: 40%;
            font-size: 130%;
            line-height: 130%;
          }

          span {
            font-size: 85%;
            line-height: 85%;
          }
        }
      }
    }
  }

  .el-upload__tip {
    line-height: 18px;
    text-align: center;
  }
}
</style>
