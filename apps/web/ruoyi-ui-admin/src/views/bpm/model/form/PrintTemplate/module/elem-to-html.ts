import { SlateElement } from '@wangeditor-next/editor'

/**
 * 生成审批记录的打印内容。
 *
 * @param _elem - 回调接收的编辑器元素
 * @param _childrenHtml - 子节点Html
 * @returns 处理后的文本
 * @since 1.0.0
 */
function processRecordToHtml(_elem: SlateElement, _childrenHtml: string): string {
  return `<span data-w-e-type="process-record" data-w-e-is-void data-w-e-is-inline>流程记录</span>`
}

const conf = {
  type: 'process-record',
  elemToHtml: processRecordToHtml
}

export default conf
