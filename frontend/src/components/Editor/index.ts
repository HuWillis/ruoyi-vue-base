import Editor from './src/Editor.vue'
import type { IDomEditor } from '@wangeditor-next/editor'

/**
 * 编辑器向父组件公开的操作。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface EditorExpose {
  /**
   * 供调用方处理 getEditorRef 事件的回调。
   *
   * @since 1.0.0
   */
  getEditorRef: () => Promise<IDomEditor>
}

export { Editor }
