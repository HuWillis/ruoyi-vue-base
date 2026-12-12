import { IButtonMenu, IDomEditor } from '@wangeditor-next/editor'

/**
 * 流程记录菜单。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class ProcessRecordMenu implements IButtonMenu {
  /**
   * 标签标识。
   *
   * @since 1.0.0
   */
  readonly tag: string
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  readonly title: string

  /**
   * 初始化实例并保存调用方传入的配置。
   *
   * @since 1.0.0
   */
  constructor() {
    this.title = '流程记录'
    this.tag = 'button'
  }

  /**
   * 读取当前取值。
   *
   * @param _editor - 编辑器实例
   * @returns 处理后的文本
   * @since 1.0.0
   */
  getValue(_editor: IDomEditor): string {
    return ''
  }

  /**
   * 判断是否为当前激活项。
   *
   * @param _editor - 编辑器实例
   * @returns 满足条件时返回 true，否则返回 false
   * @since 1.0.0
   */
  isActive(_editor: IDomEditor): boolean {
    return false
  }

  /**
   * 判断是否为是否禁用交互。
   *
   * @param _editor - 编辑器实例
   * @returns 满足条件时返回 true，否则返回 false
   * @since 1.0.0
   */
  isDisabled(_editor: IDomEditor): boolean {
    return false
  }

  /**
   * 调用当前命令的执行逻辑。
   *
   * @param editor - 编辑器实例
   * @param _value - 值
   * @since 1.0.0
   */
  exec(editor: IDomEditor, _value: string) {
    if (this.isDisabled(editor)) return
    const processRecordElem = {
      type: 'process-record',
      children: [{ text: '' }]
    }
    editor.insertNode(processRecordElem)
    editor.move(1)
  }
}

const ProcessRecordMenuConf = {
  key: 'ProcessRecordMenu',
  /**
   * 创建当前模块需要的实例。
   *
   * @returns 新创建的实例
   * @since 1.0.0
   */
  factory() {
    return new ProcessRecordMenu()
  }
}

export default ProcessRecordMenuConf
