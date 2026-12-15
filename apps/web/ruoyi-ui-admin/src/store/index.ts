import type { App } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'

const store = createPinia()

store.use(piniaPluginPersistedstate)

/**
 * 更新 upStore 配置。
 *
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupStore = (app: App<Element>) => {
  app.use(store)
}

export { store }
