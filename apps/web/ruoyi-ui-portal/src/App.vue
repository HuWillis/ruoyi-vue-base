<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { version } from '../package.json'

const language = navigator.language
const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone
const viewport = ref('')

/** 显示当前页面实际可用的 CSS 像素尺寸，随窗口缩放更新。 */
function measure() {
  viewport.value = `${window.innerWidth} × ${window.innerHeight} px`
}

onMounted(() => {
  measure()
  window.addEventListener('resize', measure)
})

onUnmounted(() => window.removeEventListener('resize', measure))
</script>

<template>
  <header>
    <svg width="30" height="30" viewBox="0 0 32 32" fill="none" aria-hidden="true">
      <path d="M2 9 16 2l14 7-14 7z" fill="#315acc" />
      <path d="m2 16 14 7 14-7M2 23l14 7 14-7" stroke="#315acc" stroke-width="3" />
    </svg>
    RuoYi Base
  </header>
  <main>
    <section>
      <span class="version">v{{ version }}</span>
      <h1>Web 用户端</h1>
    </section>
    <section>
      <h2>浏览器环境</h2>
      <dl>
        <div>
          <dt>语言</dt>
          <dd>{{ language }}</dd>
        </div>
        <div>
          <dt>时区</dt>
          <dd>{{ timezone }}</dd>
        </div>
        <div>
          <dt>窗口尺寸</dt>
          <dd>{{ viewport }}</dd>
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
  background: #f4f7fc;
  color: #172943;
}
header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 650;
  padding: 20px 6vw;
  background: #fff;
  border-bottom: 1px solid #dce4f0;
}
main {
  display: grid;
  grid-template-columns: 2fr 3fr;
  margin: clamp(32px, 13vh, 140px) auto;
  width: min(880px, 90%);
  background: #fff;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 16px 48px #183c7c0c;
}
section {
  padding: clamp(24px, 4vw, 48px);
}
section:first-child {
  color: white;
  background:
    repeating-radial-gradient(circle at 95% 140%, transparent 0 23px, #ffffff26 24px 25px),
    linear-gradient(135deg, #183d94, #3764db);
}
.version {
  font-variant-numeric: tabular-nums;
  letter-spacing: 1px;
}
h1 {
  margin: 8px 0;
  font-size: clamp(26px, 3vw, 36px);
}
h2 {
  margin: 0 0 18px;
  font-size: 20px;
}
dl {
  margin: 0;
}
dl div {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 20px;
  justify-content: space-between;
  padding: 14px 0;
  border-top: 1px solid #e1e9f4;
}
dt {
  color: #52617a;
}
dd {
  margin: 0;
  overflow-wrap: anywhere;
}
@media (max-width: 680px) {
  main {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
