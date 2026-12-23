<script lang="ts" setup>
import { useEventListener } from '@vueuse/core'
import { useDictStore } from '@/store/modules/dict'
import { isDark } from '@/utils/is'
import { useAppStore } from '@/store/modules/app'
import { useDesign } from '@/hooks/web/useDesign'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import routerSearch from '@/components/RouterSearch/index.vue'

defineOptions({ name: 'APP' })

const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('app')
const appStore = useAppStore()
const currentSize = computed(() => appStore.getCurrentSize)
const greyMode = computed(() => appStore.getGreyMode)
const { wsCache } = useCache()
const dictStore = useDictStore()

// 其他标签页切换租户时，已挂载的表单也要立即丢弃原租户选项。
useEventListener(window, 'storage', (event) => {
  if (event.storageArea !== localStorage) return
  if (
    event.key === null ||
    event.key === CACHE_KEY.TenantId ||
    event.key === CACHE_KEY.VisitTenantId
  ) {
    dictStore.clearDict()
    void dictStore.setDictMap()
  } else {
    dictStore.onDictStorageChange(event.key).catch(() => {
      console.warn('[dict] 其他标签页更新后的字典加载失败，下次读取时重试')
    })
  }
})

/**
 * 根据浏览器当前主题设置系统主题色。
 *
 * @since 1.0.0
 */
const setDefaultTheme = () => {
  let isDarkTheme = wsCache.get(CACHE_KEY.IS_DARK)
  if (isDarkTheme === null) {
    isDarkTheme = isDark()
  }
  appStore.setIsDark(isDarkTheme)
}
setDefaultTheme()
</script>
<template>
  <ConfigGlobal :size="currentSize">
    <RouterView :class="greyMode ? `${prefixCls}-grey-mode` : ''" />
    <routerSearch />
  </ConfigGlobal>
</template>
<style lang="scss">
$prefix-cls: #{$namespace}-app;

.size {
  width: 100%;
  height: 100%;
}

html,
body {
  @extend .size;

  padding: 0 !important;
  margin: 0;
  overflow: hidden;

  #app {
    @extend .size;
  }
}

.#{$prefix-cls}-grey-mode {
  filter: grayscale(100%);
}
</style>
