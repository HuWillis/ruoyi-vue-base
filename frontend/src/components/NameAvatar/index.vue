<script lang="ts" setup>
import { useTenantFile } from '@/hooks/web/useTenantFile'
defineOptions({ name: 'NameAvatar' })

const props = withDefaults(
  defineProps<{
    /**
     * 用户昵称，缺失时用通用人像。
     *
     * @since 1.0.0
     */
    name?: string
    /**
     * 自定义头像地址，为空或加载失败时显示姓名头像。
     *
     * @since 1.0.0
     */
    src?: string
    /**
     * 圆形头像直径，单位为像素，默认 36。
     *
     * @since 1.0.0
     */
    size?: number
  }>(),
  { size: 36 }
)

const displayUrl = useTenantFile(() => [props.src?.trim()])
const name = computed(() => props.name?.trim() || '')

// 同一昵称在不同页面和刷新后保持同色，无需存储或请求头像图片。
const colors = ['#007f79', '#7651c9', '#bd4e22', '#13749e', '#3069ea', '#435bc5', '#bd4273']
const background = computed(() => {
  let hash = 0
  for (const char of name.value) {
    hash = (hash * 31 + char.charCodeAt(0)) >>> 0
  }
  return colors[hash % colors.length]
})

const initials = computed(() => {
  // 初始账号是角色称谓，截取末两字会显示成“理员”。
  if (name.value === '管理员') return '管'
  const han = name.value.match(/\p{Script=Han}/gu)
  if (han) return han.slice(-2).join('')

  const words = name.value.match(/[\p{L}\p{N}]+/gu)
  if (!words) return ''
  const first = Array.from(words[0])[0]
  const last = words.length > 1 ? Array.from(words[words.length - 1])[0] : ''
  return Array.from((first + last).toUpperCase())
    .slice(0, 2)
    .join('')
})

const fontSize = computed(() => {
  const scale = Array.from(initials.value).length > 1 ? 0.35 : 0.46
  return Math.round(props.size * scale) + 'px'
})
</script>

<template>
  <ElAvatar
    :size="size"
    :src="displayUrl(src?.trim())"
    alt=""
    class="name-avatar"
    role="img"
    :aria-label="name"
  >
    <span class="name-avatar__text" :style="{ background, fontSize }">
      <template v-if="initials">{{ initials }}</template>
      <Icon v-else icon="ep:user-filled" :size="Math.round(size * 0.5)" />
    </span>
  </ElAvatar>
</template>

<style scoped>
.name-avatar {
  flex: none;
}

.name-avatar__text {
  display: grid;
  width: 100%;
  height: 100%;
  font-weight: 500;
  line-height: 1;
  color: #fff;
  white-space: nowrap;
  user-select: none;
  place-items: center;
}
</style>
