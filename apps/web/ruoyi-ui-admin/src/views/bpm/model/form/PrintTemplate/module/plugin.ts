import { DomEditor, IDomEditor } from '@wangeditor-next/editor'

/**
 * 将审批记录附加到打印内容。
 *
 * @typeParam T - 输入数据的类型
 * @param editor - 编辑器实例
 * @returns 条件满足时返回 true，否则返回 false
 * @since 1.0.0
 */
function withProcessRecord<T extends IDomEditor>(editor: T) {
  const { isInline, isVoid } = editor
  const newEditor = editor

  newEditor.isInline = (elem) => {
    const type = DomEditor.getNodeType(elem)
    if (type === 'process-record') {
      return true
    }

    return isInline(elem)
  }

  newEditor.isVoid = (elem) => {
    const type = DomEditor.getNodeType(elem)
    if (type === 'process-record') {
      return true
    }

    return isVoid(elem)
  }

  return newEditor
}

export default withProcessRecord
