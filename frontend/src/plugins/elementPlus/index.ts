import type { App } from 'vue'

import { ElLoading } from 'element-plus'

/**
 * 更新 upElementPlus 配置。
 *
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupElementPlus = (app: App<Element>) => {
  app.use(ElLoading)
}
