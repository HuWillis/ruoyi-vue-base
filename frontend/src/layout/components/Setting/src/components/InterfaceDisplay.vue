<script lang="ts" setup>
import { setCssVar } from '@/utils'

import { useDesign } from '@/hooks/web/useDesign'
import { useWatermark } from '@/hooks/web/useWatermark'
import { useAppStore } from '@/store/modules/app'
import { isHeaderNavLayout } from '@/utils/layout'

defineOptions({ name: 'InterfaceDisplay' })

const { t } = useI18n()
const { getPrefixCls } = useDesign()
const { setWatermark } = useWatermark()
const prefixCls = getPrefixCls('interface-display')
const appStore = useAppStore()

const water = ref()

/**
 * 面包屑。
 *
 * @since 1.0.0
 */
const breadcrumb = ref(appStore.getBreadcrumb)

/**
 * 同步面包屑导航设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const breadcrumbChange = (show: boolean) => {
  appStore.setBreadcrumb(show)
}

/**
 * 面包屑图标。
 *
 * @since 1.0.0
 */
const breadcrumbIcon = ref(appStore.getBreadcrumbIcon)

/**
 * 同步面包屑导航图标设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const breadcrumbIconChange = (show: boolean) => {
  appStore.setBreadcrumbIcon(show)
}

/**
 * 折叠图标。
 *
 * @since 1.0.0
 */
const hamburger = ref(appStore.getHamburger)

/**
 * 同步菜单折叠按钮设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const hamburgerChange = (show: boolean) => {
  appStore.setHamburger(show)
}

/**
 * 全屏图标。
 *
 * @since 1.0.0
 */
const screenfull = ref(appStore.getScreenfull)

/**
 * 同步全屏设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const screenfullChange = (show: boolean) => {
  appStore.setScreenfull(show)
}

/**
 * 尺寸图标。
 *
 * @since 1.0.0
 */
const size = ref(appStore.getSize)

/**
 * 同步尺寸设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const sizeChange = (show: boolean) => {
  appStore.setSize(show)
}

/**
 * 多语言图标。
 *
 * @since 1.0.0
 */
const locale = ref(appStore.getLocale)

/**
 * 同步当前语言标识设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const localeChange = (show: boolean) => {
  appStore.setLocale(show)
}

/**
 * 消息图标。
 *
 * @since 1.0.0
 */
const message = ref(appStore.getMessage)

/**
 * 同步提示内容设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const messageChange = (show: boolean) => {
  appStore.setMessage(show)
}

/**
 * 标签页。
 *
 * @since 1.0.0
 */
const tagsView = ref(appStore.getTagsView)

/**
 * 同步标签视图设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const tagsViewChange = (show: boolean) => {
  // 切换标签栏显示时，同步切换标签栏的高度
  // 显示时去掉内联值，回落 var.css 的标签栏高度（38px）
  if (show) {
    document.documentElement.style.removeProperty('--tags-view-height')
  } else {
    setCssVar('--tags-view-height', '0px')
  }
  appStore.setTagsView(show)
}

/**
 * 标签页沉浸。
 *
 * @since 1.0.0
 */
const tagsViewImmerse = ref(appStore.getTagsViewImmerse)

/**
 * 同步标签页沉浸模式设置。
 *
 * @param immerse - 是否使用沉浸模式
 * @since 1.0.0
 */
const tagsViewImmerseChange = (immerse: boolean) => {
  appStore.setTagsViewImmerse(immerse)
}

/**
 * 标签页图标。
 *
 * @since 1.0.0
 */
const tagsViewIcon = ref(appStore.getTagsViewIcon)

/**
 * 同步标签视图图标设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const tagsViewIconChange = (show: boolean) => {
  appStore.setTagsViewIcon(show)
}

/**
 * 应用图标。
 *
 * @since 1.0.0
 */
const logo = ref(appStore.getLogo)

/**
 * 同步标识图设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const logoChange = (show: boolean) => {
  appStore.setLogo(show)
}

/**
 * 菜单手风琴。
 *
 * @since 1.0.0
 */
const uniqueOpened = ref(appStore.getUniqueOpened)

/**
 * 同步是否只展开一个子菜单设置。
 *
 * @param uniqueOpened - 是否只展开一个子菜单
 * @since 1.0.0
 */
const uniqueOpenedChange = (uniqueOpened: boolean) => {
  appStore.setUniqueOpened(uniqueOpened)
}

/**
 * 固定头部。
 *
 * @since 1.0.0
 */
const fixedHeader = ref(appStore.getFixedHeader)

/**
 * 同步固定顶部栏设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const fixedHeaderChange = (show: boolean) => {
  appStore.setFixedHeader(show)
}

/**
 * 页脚。
 *
 * @since 1.0.0
 */
const footer = ref(appStore.getFooter)

/**
 * 同步页脚设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const footerChange = (show: boolean) => {
  appStore.setFooter(show)
}

/**
 * 灰色模式。
 *
 * @since 1.0.0
 */
const greyMode = ref(appStore.getGreyMode)

/**
 * 同步灰色模式设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const greyModeChange = (show: boolean) => {
  appStore.setGreyMode(show)
}

/**
 * 固定菜单。
 *
 * @since 1.0.0
 */
const fixedMenu = ref(appStore.getFixedMenu)

/**
 * 同步固定菜单设置。
 *
 * @param show - 是否显示
 * @since 1.0.0
 */
const fixedMenuChange = (show: boolean) => {
  appStore.setFixedMenu(show)
}

/**
 * 设置水印。
 *
 * @since 1.0.0
 */
const setWater = () => {
  setWatermark(water.value)
}

const layout = computed(() => appStore.getLayout)

watch(
  () => layout.value,
  (n) => {
    if (isHeaderNavLayout(n)) {
      appStore.setCollapse(false)
    }
  }
)
</script>

<template>
  <div :class="prefixCls">
    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.breadcrumb') }}</span>
      <ElSwitch v-model="breadcrumb" @change="breadcrumbChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.breadcrumbIcon') }}</span>
      <ElSwitch v-model="breadcrumbIcon" @change="breadcrumbIconChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.hamburgerIcon') }}</span>
      <ElSwitch v-model="hamburger" @change="hamburgerChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.screenfullIcon') }}</span>
      <ElSwitch v-model="screenfull" @change="screenfullChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.sizeIcon') }}</span>
      <ElSwitch v-model="size" @change="sizeChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.localeIcon') }}</span>
      <ElSwitch v-model="locale" @change="localeChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.messageIcon') }}</span>
      <ElSwitch v-model="message" @change="messageChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.tagsView') }}</span>
      <ElSwitch v-model="tagsView" @change="tagsViewChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.tagsViewImmerse') }}</span>
      <ElSwitch v-model="tagsViewImmerse" @change="tagsViewImmerseChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.tagsViewIcon') }}</span>
      <ElSwitch v-model="tagsViewIcon" @change="tagsViewIconChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.logo') }}</span>
      <ElSwitch v-model="logo" @change="logoChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.uniqueOpened') }}</span>
      <ElSwitch v-model="uniqueOpened" @change="uniqueOpenedChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.fixedHeader') }}</span>
      <ElSwitch v-model="fixedHeader" @change="fixedHeaderChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.footer') }}</span>
      <ElSwitch v-model="footer" @change="footerChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.greyMode') }}</span>
      <ElSwitch v-model="greyMode" @change="greyModeChange" />
    </div>

    <div class="flex items-center justify-between">
      <span class="text-14px">{{ t('setting.fixedMenu') }}</span>
      <ElSwitch v-model="fixedMenu" @change="fixedMenuChange" />
    </div>

    <div class="flex items-center justify-between gap-10px">
      <span class="shrink-0 whitespace-nowrap text-14px">{{ t('watermark.watermark') }}</span>
      <ElInput v-model="water" class="min-w-0 flex-1" @change="setWater()" />
    </div>
  </div>
</template>
