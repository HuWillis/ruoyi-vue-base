<script setup lang="ts">
// 直接引用组件文件，避免与 VideoPlayer/index.ts 形成循环导入
import VideoPlayer from '@/components/VideoPlayer/src/VideoPlayer.vue'
import { ElOverlay } from 'element-plus'
import { ref, nextTick } from 'vue'
import { Icon } from '@/components/Icon'

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 是否显示。
   *
   * @since 1.0.0
   */
  show: {
    type: Boolean,
    default: false
  },
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url: {
    type: String,
    required: true
  },
  /**
   * 视频封面地址。
   *
   * @since 1.0.0
   */
  poster: {
    type: String,
    default: ''
  },
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: {
    type: String,
    default: ''
  }
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  /**
   * 请求关闭组件的事件。
   *
   * @since 1.0.0
   */
  close: []
}>()

const visible = ref(props.show)

/**
 * 幂等：背景、内层容器、关闭按钮可能先后触发，只处理第一次。
 *
 * @since 1.0.0
 */
const close = async () => {
  if (!visible.value) return
  visible.value = false
  await nextTick()
  emit('close')
}
</script>
<template>
  <ElOverlay v-show="visible" @click="close">
    <div class="w-full h-full flex justify-center items-center relative" @click="close">
      <div
        role="button"
        tabindex="0"
        title="关闭"
        aria-label="关闭"
        class="w-44px h-44px color-[#fff] bg-[var(--el-text-color-regular)] rounded-full border-[#fff] flex justify-center items-center cursor-pointer absolute top-40px right-40px"
        @click.stop="close"
        @keydown.enter.prevent="close"
        @keydown.space.prevent="close"
      >
        <Icon icon="ep:close" :size="24" />
      </div>
      <!-- 点击视频区域（播放、进度条等）不关闭弹层 -->
      <div @click.stop>
        <VideoPlayer :url="url" :poster="poster" />
      </div>
    </div>
  </ElOverlay>
</template>
