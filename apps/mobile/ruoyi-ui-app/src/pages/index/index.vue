<script setup lang="ts">
import { onResize } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { versionName } from '../../manifest.json'

const { system } = uni.getDeviceInfo()
const { language } = uni.getAppBaseInfo()
const viewport = ref(uni.getWindowInfo())

onResize(() => {
  viewport.value = uni.getWindowInfo()
})
</script>

<template>
  <view class="screen">
    <view class="identity">
      <text class="brand">RuoYi Base</text>
      <text>App · v{{ versionName }}</text>
    </view>
    <view class="details">
      <view class="row">
        <text>操作系统</text>
        <text>{{ system }}</text>
      </view>
      <view class="row">
        <text>应用语言</text>
        <text>{{ language }}</text>
      </view>
      <view class="row">
        <text>窗口尺寸</text>
        <text>{{ viewport.windowWidth }} × {{ viewport.windowHeight }} px</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.screen {
  padding: 36rpx;
}
.identity {
  display: flex;
  flex-direction: column;
  background: #2355ba;
  border-radius: 32rpx;
  padding: 46rpx 36rpx;
  color: #fff;
}
.brand {
  font-size: 48rpx;
  font-weight: 600;
}
.details {
  margin-top: 28rpx;
  padding: 0 32rpx;
  background: #fff;
  border-radius: 28rpx;
}
.row {
  display: flex;
  justify-content: space-between;
  padding: 28rpx 0;
}
.row + .row {
  border-top: 1px solid #e1e9f4;
}
</style>
