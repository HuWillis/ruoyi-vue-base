<script setup lang="ts">
import { Editor, Toolbar } from '@wangeditor-next/editor-for-vue'
import { IDomEditor } from '@wangeditor-next/editor'
import MentionModal from './MentionModal.vue'
import { setupWangEditorPlugin } from '@/views/bpm/model/form/PrintTemplate'

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['confirm'])

// wangEditor 插件注册（流程记录、@mention）：需在创建编辑器之前完成
setupWangEditorPlugin()

/**
 * isShowModal 的响应式状态。
 *
 * @since 1.0.0
 */
const isShowModal = ref(false)
/**
 * 显示对话框。
 *
 * @since 1.0.0
 */
const showModal = () => {
  isShowModal.value = true
}
/**
 * 隐藏对话框。
 *
 * @since 1.0.0
 */
const hideModal = () => {
  isShowModal.value = false
}
/**
 * 在光标位置插入提及的用户。
 *
 * @param id - 记录编号
 * @param name - 名称
 * @since 1.0.0
 */
const insertMention = (id: any, name: any) => {
  const mentionNode = {
    type: 'mention',
    value: name,
    info: { id, source: name.startsWith('[表单]') ? 'form' : 'process' },
    children: [{ text: '' }]
  }
  const editor = editorRef.value
  if (editor) {
    editor.restoreSelection()
    editor.deleteBackward('character')
    editor.insertNode(mentionNode)
    editor.move(1)
  }
}

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 打开当前面板并准备展示数据。
 *
 * @param template - 模板
 * @since 1.0.0
 */
const open = async (template: string) => {
  dialogVisible.value = true
  valueHtml.value = template
}
defineExpose({ open })
/**
 * 处理确认操作事件。
 *
 * @since 1.0.0
 */
const handleConfirm = () => {
  emit('confirm', valueHtml.value)
  dialogVisible.value = false
}

/**
 * Editor 相关。
 *
 * @since 1.0.0
 */
const editorRef = shallowRef<IDomEditor>()
const editorId = ref('wangEditor-1')
const toolbarConfig = {
  excludeKeys: ['group-video'],
  insertKeys: {
    index: 31,
    keys: ['ProcessRecordMenu']
  }
}
const editorConfig = {
  placeholder: '请输入内容...',
  EXTEND_CONF: {
    mentionConfig: {
      showModal,
      hideModal
    }
  }
}
const valueHtml = ref()
/**
 * 处理 Created 事件。
 *
 * @param editor - 编辑器实例
 * @since 1.0.0
 */
const handleCreated = (editor: IDomEditor) => {
  editorRef.value = editor
}

/** 初始化 */
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) {
    return
  }
  editor.destroy()
})
</script>

<template>
  <el-dialog v-model="dialogVisible" title="自定义模板" fullscreen>
    <div class="mx-10px">
      <el-alert
        title="输入 @ 可选择插入流程表单选项和默认选项"
        type="info"
        show-icon
        :closable="false"
      />
    </div>
    <div class="m-10px border border-[#ccc] border-solid">
      <Toolbar
        class="border-b border-b-[#ccc] border-b-solid"
        :editor="editorRef"
        :editorId="editorId"
        :defaultConfig="toolbarConfig"
      />
      <Editor
        class="h-500px overflow-y-hidden"
        v-model="valueHtml"
        :defaultConfig="editorConfig"
        :editorId="editorId"
        @on-created="handleCreated"
      />
      <MentionModal
        v-if="isShowModal"
        @hide-mention-modal="hideModal"
        @insert-mention="insertMention"
      />
    </div>
    <div class="float-right mr-10px">
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleConfirm">确 定</el-button>
    </div>
  </el-dialog>
</template>

<style src="@wangeditor-next/editor/dist/css/style.css"></style>
