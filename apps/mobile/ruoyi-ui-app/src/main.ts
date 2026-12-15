import { createSSRApp } from 'vue'
import App from './App.vue'

/**
 * 为当前 App 实例创建 Vue 上下文，交给 uni-app 托管页面生命周期。
 *
 * @returns 仅属于本次启动的应用实例
 * @since 1.0.0
 */
export function createApp() {
  return { app: createSSRApp(App) }
}
