<!-- 网页 iframe 组件 (Element Plus 版本 - Vue3) -->
<template>
  <div class="iframe-component">
    <!-- iframe 预览 -->
    <div v-if="showPreview" class="iframe-preview">
      <iframe
        :src="displayUrl"
        :width="width"
        :height="height"
        :frameborder="frameborder"
        :allowfullscreen="allowfullscreen"
        :loading="loading"
        :sandbox="sandbox || undefined"
        class="iframe-content"
      ></iframe>
    </div>

    <!-- 无 URL 或无效 URL 提示 -->
    <div v-else class="iframe-placeholder">
      <el-empty description="请在右侧属性面板配置 URL 地址" />
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { isUrl } from '@/utils/is'

defineOptions({ name: 'IframeComponent' })

/**
 * 组件接收的属性。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface Props {
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue?: string
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url?: string
  /**
   * 显示高度。
   *
   * @since 1.0.0
   */
  height?: string
  /**
   * 显示宽度。
   *
   * @since 1.0.0
   */
  width?: string
  /**
   * 内嵌页面的边框设置。
   *
   * @since 1.0.0
   */
  frameborder?: string
  /**
   * 是否启用 allowfullscreen。
   *
   * @since 1.0.0
   */
  allowfullscreen?: boolean
  /**
   * 是否正在加载。
   *
   * @since 1.0.0
   */
  loading?: 'eager' | 'lazy'
  /**
   * 内嵌页面的沙箱限制。
   *
   * @since 1.0.0
   */
  sandbox?: string
  /**
   * 表单设计器注入的上下文。
   *
   * @since 1.0.0
   */
  formCreateInject?: any
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  url: '',
  height: '500px',
  width: '100%',
  frameborder: '0',
  allowfullscreen: true,
  loading: 'lazy',
  sandbox: ''
})

/**
 * 显示的 URL（优先使用 url prop，其次使用 modelValue）
 *
 * @since 1.0.0
 */
const displayUrl = computed(() => props.url || props.modelValue || '')
/**
 * 是否显示预览。
 *
 * @since 1.0.0
 */
const showPreview = computed(() => {
  return displayUrl.value && isUrl(displayUrl.value)
})
</script>

<style scoped>
.iframe-component {
  width: 100%;
}

.iframe-preview {
  overflow: hidden;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.iframe-content {
  display: block;
  border: none;
}

.iframe-placeholder {
  display: flex;
  min-height: 200px;
  background-color: #fafafa;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  align-items: center;
  justify-content: center;
}
</style>
