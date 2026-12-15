<script lang="ts" setup>
import { useDesign } from '@/hooks/web/useDesign'

defineOptions({ name: 'ContentWrap' })

const { getPrefixCls } = useDesign()

const prefixCls = getPrefixCls('content-wrap')

withDefaults(
  defineProps<{
    /**
     * 显示标题。
     *
     * @since 1.0.0
     */
    title?: string
    /**
     * 提示内容。
     *
     * @since 1.0.0
     */
    message?: string
    /**
     * 正文样式。
     *
     * @since 1.0.0
     */
    bodyStyle?: Record<string, any>
  }>(),
  {
    title: '',
    message: '',
    /**
     * 每个实例返回新的默认对象（与原 propTypes.object.def 的拷贝工厂一致）；默认内边距保持 10px。
     *
     * @returns 组装后的配置对象
     * @since 1.0.0
     */
    bodyStyle: () => ({ padding: '10px', overflow: 'hidden' })
  }
)
</script>

<template>
  <ElCard :body-style="bodyStyle" :class="[prefixCls, 'mb-15px']" shadow="never">
    <template v-if="title" #header>
      <div class="flex items-center">
        <span class="text-16px font-700">{{ title }}</span>
        <ElTooltip v-if="message" effect="dark" placement="right">
          <template #content>
            <div class="max-w-200px">{{ message }}</div>
          </template>
          <Icon :size="14" class="ml-5px" icon="ep:question-filled" />
        </ElTooltip>
        <div class="flex flex-grow pl-20px">
          <slot name="header"></slot>
        </div>
      </div>
    </template>
    <slot></slot>
  </ElCard>
</template>
