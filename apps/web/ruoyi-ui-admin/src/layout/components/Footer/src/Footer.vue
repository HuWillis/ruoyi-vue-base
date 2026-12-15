<script lang="ts" setup>
import { useAppStore } from '@/store/modules/app'
import { useDesign } from '@/hooks/web/useDesign'

defineOptions({ name: 'Footer' })

const { getPrefixCls } = useDesign()

const prefixCls = getPrefixCls('footer')

const appStore = useAppStore()

const title = computed(() => appStore.getTitle)
const year = new Date().getFullYear()
</script>

<template>
  <footer
    :class="prefixCls"
    class="h-[var(--app-footer-height)] bg-[var(--app-content-bg-color)] truncate text-center text-12px leading-[var(--app-footer-height)] text-[var(--el-text-color-regular)]"
  >
    © {{ year }} {{ title }}
  </footer>
</template>
