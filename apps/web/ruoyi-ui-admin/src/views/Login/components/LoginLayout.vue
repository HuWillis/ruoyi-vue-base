<template>
  <main :class="[prefixCls, { 'is-dark': appStore.getIsDark }]">
    <div class="cloud-sky" aria-hidden="true"></div>
    <header class="login-header">
      <span class="brand-name">{{ underlineToHump(appStore.getTitle) }}</span>
      <div class="login-tools">
        <ThemeSwitch
          :model-value="appStore.getIsDark"
          @update:model-value="appStore.setIsDark($event)"
        />
        <span class="tool-divider" aria-hidden="true"></span>
        <LocaleDropdown color="var(--login-tool-color)" />
      </div>
    </header>

    <section class="login-visual">
      <div class="visual-copy">
        <h1>{{ t('login.welcome') }}</h1>
        <p>{{ t('login.message') }}</p>
      </div>
      <img
        class="cloud-base"
        src="@/assets/imgs/login-cloud-base.webp"
        srcset="
          @/assets/imgs/login-cloud-base-small.webp   448w,
          @/assets/imgs/login-cloud-base-medium.webp  832w,
          @/assets/imgs/login-cloud-base.webp        1500w
        "
        sizes="(max-width: 685px) min(44vw, 223px), min(55vw, 830px)"
        decoding="async"
        fetchpriority="low"
        width="1500"
        height="925"
        alt=""
      />
    </section>

    <section class="form-stage">
      <div class="form-card">
        <slot></slot>
      </div>
    </section>
  </main>
</template>

<script lang="ts" setup>
import { underlineToHump } from '@/utils'
import { useDesign } from '@/hooks/web/useDesign'
import { useAppStore } from '@/store/modules/app'
import { ThemeSwitch } from '@/layout/components/ThemeSwitch'
import { LocaleDropdown } from '@/layout/components/LocaleDropdown'

defineOptions({ name: 'LoginLayout' })

const { t } = useI18n()
const appStore = useAppStore()
const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('login')
</script>

<style lang="scss" scoped>
$prefix-cls: #{$namespace}-login;

.#{$prefix-cls} {
  --login-ink: #101d36;
  --login-muted: #52617a;
  --login-panel: #f1f6ff;
  --login-card: #fff;
  --login-field: #f6f8fc;
  --login-line: #e0e6f0;
  --login-tool-color: #34405a;
  --login-control-height: clamp(44px, 4.3vw, 49px);
  --login-gap: clamp(18px, 1.8vw, 21px);

  position: relative;
  display: grid;
  width: 100%;
  height: 100%;
  overflow: hidden auto;
  color: var(--login-ink);
  background:
    radial-gradient(ellipse at 90% 97%, rgb(92 168 255 / 14%), transparent 35%), var(--login-panel);
  isolation: isolate;
  grid-template-columns: minmax(0, 54fr) minmax(350px, 46fr);

  &.is-dark {
    --login-ink: #f3f7ff;
    --login-muted: #b8c7df;
    --login-panel: #0e1525;
    --login-card: #161f32;
    --login-field: #101b2f;
    --login-line: #344664;
    --login-tool-color: #dce6fb;
  }
}

// 整页负责滚动，注册和找回密码等长表单不会裁掉顶部或底部的按钮。
.cloud-sky {
  position: fixed;
  z-index: -1;
  width: min(59%, 100% - 315px);
  overflow: hidden;
  pointer-events: none;
  background:
    radial-gradient(ellipse at 10% 3%, rgb(9 97 198 / 34%), transparent 53%),
    radial-gradient(ellipse at 58% 71%, rgb(10 112 250 / 47%), transparent 60%),
    linear-gradient(154deg, #081c3c, #103675 74%, #082559);
  inset: 0 auto 0 0;
  clip-path: polygon(0 0, 92% 0, 100% 100%, 0 100%);

  &::before {
    position: absolute;
    background: radial-gradient(circle, rgb(152 191 250 / 18%) 1px, transparent 1.45px) 0 0 / 22px
      22px;
    content: '';
    inset: 0;
    mask-image: linear-gradient(25deg, transparent, #000 55%, transparent);
  }

  &::after {
    position: absolute;
    top: -51%;
    right: -47%;
    width: 99%;
    border: 1px solid rgb(147 196 255 / 14%);
    border-radius: 50%;
    content: '';
    box-shadow:
      0 0 0 71px rgb(144 189 255 / 2%),
      0 0 0 128px rgb(144 189 255 / 1.6%);
    aspect-ratio: 1;
  }
}

.login-header {
  position: absolute;
  top: 0;
  z-index: 1;
  display: flex;
  width: 100%;
  padding: clamp(14px, 1.6vh, 24px) 4vw;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.brand-name {
  max-width: 45vw;
  overflow: hidden;
  font-size: clamp(17px, 1.8vw, 22px);
  font-weight: 650;
  letter-spacing: -0.025em;
  color: white;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.login-tools {
  display: flex;
  padding: 5px 10px;
  color: var(--login-tool-color);
  background: var(--login-card);
  border: 1px solid var(--login-line);
  border-radius: 999px;
  box-shadow: 0 4px 18px rgb(0 42 99 / 5%);
  gap: 10px;
  align-items: center;
}

.tool-divider {
  width: 1px;
  height: 16px;
  background: var(--login-line);
}

.login-visual {
  position: sticky;
  top: 0;
  display: flex;
  height: 100vh;
  height: 100dvh;
  padding: 68px 0 0;
  color: white;
  flex-direction: column;
  align-self: start;
  justify-content: center;
}

.visual-copy {
  padding: 0 3vw 0 6.2vw;

  h1 {
    margin: 0;
    font-size: clamp(30px, min(4.26vw, 7.6vh), 60px);
    font-weight: 700;
    line-height: 1.3;
    letter-spacing: 0.015em;
  }

  p {
    margin: 12px 0 0;
    font-size: clamp(14px, 1.64vw, 20px);
    line-height: 1.65;
    letter-spacing: 0.045em;
    color: #c4d9f7;
  }
}

.cloud-base {
  display: block;
  width: min(102%, 830px);
  height: auto;
  max-width: none;
  min-height: 0;
  margin-top: min(2.2vw, 4vh);
  object-fit: contain;
  align-self: center;
}

.form-stage {
  display: grid;
  min-width: 0;
  padding: max(74px, 8vh) 4.7vw max(32px, 4vh) 1.1vw;
  grid-template-columns: minmax(0, 1fr);
  place-items: center;
}

.form-card {
  position: relative;
  width: min(100%, 448px);
  padding: clamp(31px, 3.6vw, 42px) clamp(23px, 3.42vw, 40px) clamp(27px, 3.2vw, 37px);
  background: var(--login-card);
  border-radius: 25px;
  box-shadow:
    0 24px 59px -9px rgb(15 59 120 / 12%),
    0 1px 10px rgb(23 57 104 / 3%);

  &::before {
    position: absolute;
    top: 0;
    left: 7%;
    width: 17%;
    height: 3px;
    background: linear-gradient(100deg, #2f74fb, #18c2ec);
    border-radius: 0 0 4px 4px;
    content: '';
  }

  :deep(.el-divider__text),
  :deep(.el-card) {
    background-color: var(--login-card);
  }

  :deep(.el-divider__text) {
    padding-inline: 16px;
    color: var(--login-ink);
    white-space: nowrap;
  }

  :deep(.el-form-item) {
    margin-bottom: var(--login-gap);
  }

  :deep(.el-input__wrapper) {
    min-height: var(--login-control-height);
  }

  :deep(.el-input:not(.el-input-group) > .el-input__wrapper) {
    border-radius: 11px;
  }

  :deep(.el-input:not(.is-disabled) > .el-input__wrapper) {
    background: var(--login-field);
    box-shadow: inset 0 0 0 1px var(--login-line);
  }

  :deep(.el-input:not(.is-disabled) > .el-input__wrapper:hover) {
    box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--el-color-primary) 42%, var(--login-line));
  }

  :deep(.el-input:not(.is-disabled) > .el-input__wrapper.is-focus) {
    background: var(--login-card);
    box-shadow:
      inset 0 0 0 1.5px var(--el-color-primary),
      0 0 0 3px rgb(52 126 223 / 10%);
  }

  :deep(.el-form-item.is-error .el-input > .el-input__wrapper) {
    box-shadow: inset 0 0 0 1px var(--el-color-danger);
  }

  :deep(.el-input__inner) {
    color: var(--login-ink);
  }

  :deep(.el-checkbox__label) {
    color: var(--login-muted);
  }

  :deep(.el-button:not(.is-link, .is-text)) {
    min-height: var(--login-control-height);
    border-radius: 11px;
  }

  :deep(.el-button--primary:not(.is-link, .is-text, .is-plain)) {
    font-size: 16px;
    font-weight: 650;
    box-shadow: 0 11px 22px -9px color-mix(in srgb, var(--el-color-primary) 52%, transparent);
  }
}

@media (width <= 930px) {
  .form-stage {
    padding-inline: 1vw 3.7vw;
  }
}

@media (height <= 750px) {
  .#{$prefix-cls} {
    --login-gap: 18px;
    --login-control-height: 44px;
  }

  .form-stage {
    padding-block: 68px 18px;
  }

  .form-card {
    padding-block: 26px 22px;
  }
}

// 手机上保留标题和缩小的基座插画，表单独占一行。
@media (width <= 685px) {
  .#{$prefix-cls} {
    --login-tool-color: #fff;

    display: block;
  }

  .cloud-sky {
    width: 100%;
    height: 350px;
    clip-path: polygon(0 0, 100% 0, 100% 92%, 0 100%);
  }

  .login-header {
    padding: max(12px, env(safe-area-inset-top)) 5.5vw 0;
  }

  .brand-name {
    max-width: 52vw;
    font-size: 16px;
  }

  .login-tools {
    padding: 4px;
    background: transparent;
    border: none;
    box-shadow: none;
  }

  .tool-divider {
    background: rgb(198 225 255 / 40%);
  }

  .login-visual {
    position: relative;
    height: auto;
    min-height: 182px;
    padding-block: max(64px, 52px + env(safe-area-inset-top)) 12px;
    flex-direction: row;
    align-items: center;
  }

  .visual-copy {
    padding: 0 0 0 5.5vw;
    flex: 1;

    h1 {
      font-size: clamp(20px, 5.5vw, 30px);
      letter-spacing: 0;
    }

    p {
      margin-top: 7px;
      font-size: clamp(11px, 2.91vw, 14px);
      letter-spacing: 0;
    }
  }

  .cloud-base {
    width: min(44%, 223px);
    margin: 0;
  }

  .form-stage {
    padding: 0 max(12px, 4.5vw) max(24px, env(safe-area-inset-bottom));
  }

  .form-card {
    padding: 27px clamp(16px, 5.3vw, 28px) 25px;
  }

  .form-card :deep(.el-input__inner) {
    font-size: 16px;
  }
}

@media (width <= 685px) and (height <= 750px) {
  .login-visual {
    min-height: 154px;
    padding-block: max(58px, 48px + env(safe-area-inset-top)) 6px;
  }

  .cloud-base {
    max-height: 96px;
  }

  .form-stage {
    padding-bottom: max(14px, env(safe-area-inset-bottom));
  }
}
</style>
