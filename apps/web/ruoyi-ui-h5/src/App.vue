<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { version } from '../package.json'

const language = navigator.language
const width = ref(window.innerWidth)
const height = ref(window.innerHeight)
const pixelRatio = ref(window.devicePixelRatio)

/** 横竖屏切换及浏览器缩放后重新读取布局视口，单位为 CSS 像素。 */
function measure() {
  width.value = window.innerWidth
  height.value = window.innerHeight
  pixelRatio.value = window.devicePixelRatio
}

onMounted(() => window.addEventListener('resize', measure))
onUnmounted(() => window.removeEventListener('resize', measure))
</script>

<template>
  <main>
    <header>
      <span>RuoYi Base</span>
      <h1>移动网页</h1>
      <span>H5 · v{{ version }}</span>
    </header>
    <section>
      <h2>显示环境</h2>
      <dl>
        <div>
          <dt>窗口尺寸</dt>
          <dd>{{ width }} × {{ height }} px</dd>
        </div>
        <div>
          <dt>像素比</dt>
          <dd>{{ pixelRatio }}</dd>
        </div>
        <div>
          <dt>浏览器语言</dt>
          <dd>{{ language }}</dd>
        </div>
      </dl>
    </section>
  </main>
</template>

<style>
body {
  margin: 0;
  font:
    16px/1.6 system-ui,
    sans-serif;
  background: #f3f6fa;
  color: #172943;
}
main {
  margin: auto;
  max-width: 480px;
  padding: max(28px, env(safe-area-inset-top)) max(18px, env(safe-area-inset-right))
    max(24px, env(safe-area-inset-bottom)) max(18px, env(safe-area-inset-left));
}
header {
  padding: 28px 24px;
  color: #fff;
  background:
    repeating-radial-gradient(circle at 100% 120%, transparent 0 18px, #ffffff24 19px 20px),
    linear-gradient(135deg, #143f72, #08677c);
  border-radius: 22px;
}
header span {
  font-size: 14px;
  letter-spacing: 0.7px;
}
h1 {
  margin: 16px 0 4px;
  font-size: 28px;
}
section {
  padding: 22px;
  margin-top: 20px;
  border-radius: 22px;
  background: white;
}
h2 {
  margin: 0 0 14px;
  font-size: 18px;
}
dl,
dd {
  margin: 0;
}
dl div {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 4px 12px;
  padding: 14px 0;
  border-top: 1px solid #e1e9f4;
}
dt {
  color: #52617a;
}
dd {
  font-variant-numeric: tabular-nums;
  overflow-wrap: anywhere;
}
</style>
