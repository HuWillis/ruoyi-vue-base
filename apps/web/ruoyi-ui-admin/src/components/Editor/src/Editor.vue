<script lang="ts" setup>
import { PropType } from 'vue'
import { Editor, Toolbar } from '@wangeditor-next/editor-for-vue'
import { i18nChangeLanguage, IDomEditor, IEditorConfig } from '@wangeditor-next/editor'
import { isNumber } from '@/utils/is'
import { ElMessage } from 'element-plus'
import { useLocaleStore } from '@/store/modules/locale'
import { useUpload } from '@/components/UploadFile/src/useUpload'
import merge from 'lodash-es/merge'
import { setupWangEditorPlugin } from '@/views/bpm/model/form/PrintTemplate'

defineOptions({ name: 'Editor' })

// wangEditor 插件注册：需在创建编辑器之前完成
setupWangEditorPlugin()

/**
 * InsertFnType 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type InsertFnType = (url: string, alt: string, href: string) => void
/**
 * 视频插入回调：视频地址、封面地址。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type InsertVideoFnType = (src: string, poster: string) => void // 视频插入回调：视频地址、封面地址

const localeStore = useLocaleStore()

// wangEditor 界面语言跟随无刷新语言切换：immediate 保持初始化时设置一次
watch(
  () => localeStore.getCurrentLocale.lang,
  (lang) => i18nChangeLanguage(lang),
  { immediate: true }
)

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 编辑器实例编号。
   *
   * @since 1.0.0
   */
  editorId: { type: String, default: 'wangEditor-1' },
  /**
   * 显示高度。
   *
   * @since 1.0.0
   */
  height: { type: [Number, String], default: '500px' },
  /**
   * 富文本编辑器配置。
   *
   * @since 1.0.0
   */
  editorConfig: {
    type: Object as PropType<Partial<IEditorConfig>>,
    /**
     * 为 editorConfig 提供未传入属性时的默认值。
     *
     * @returns 未指定 editorConfig 时使用的值
     * @since 1.0.0
     */
    default: () => undefined
  },
  /**
   * 是否为只读状态。
   *
   * @since 1.0.0
   */
  readonly: { type: Boolean, default: false },
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue: { type: String, default: '' },
  /**
   * 目录。
   *
   * @since 1.0.0
   */
  directory: { type: String, default: 'editor-default' },
  /**
   * 上传图片。
   *
   * @since 1.0.0
   */
  uploadImage: Function as PropType<(file: File) => Promise<string>>,
  /**
   * 上传视频时使用的配置。
   *
   * @since 1.0.0
   */
  uploadVideo: Function as PropType<(file: File) => Promise<string>>
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['change', 'update:modelValue'])

// 使用项目的上传方法，实现逐个文件上传
const { httpRequest: imageHttpRequest } = useUpload(`${props.directory}-image`)
const { httpRequest: videoHttpRequest } = useUpload(`${props.directory}-video`)

/**
 * 编辑器实例，必须用 shallowRef。
 *
 * @since 1.0.0
 */
const editorRef = shallowRef<IDomEditor>()

const valueHtml = ref('')

watch(
  () => props.modelValue,
  (val: string) => {
    if (!val) {
      val = ''
    }
    if (val === unref(valueHtml)) return
    valueHtml.value = val
  },
  {
    immediate: true
  }
)

// 外部清空兜底：内层 Editor 仅在 modelValue 与其 onChange 记录的值不同时才 setHtml，而初值经 createEditor 渲染、
// 不触发 onChange，导致初值后的首次外部清空被内层跳过。post 回调在本组件及内层 Editor（含其 watch）更新后执行，
// 此时编辑器仍非空才补一次清空；内层已正常清空时 isEmpty() 为 true，不会重复操作
watch(
  () => props.modelValue,
  (val) => {
    if (val) return
    const editor = editorRef.value
    if (!editor || editor.isEmpty()) return
    editor.setHtml('')
  },
  { flush: 'post' }
)

// 监听
watch(
  () => valueHtml.value,
  (val: string) => {
    emit('update:modelValue', val)
  }
)
watch(
  () => props.readonly,
  async (val) => {
    // 特殊：等待 editorRef 渲染完成
    if (!editorRef.value) {
      await nextTick()
    }
    if (val) {
      editorRef.value?.disable()
    } else {
      editorRef.value?.enable()
    }
  }
)

// 内层 Editor 在其 onMounted 中按当时的 modelValue 同步 createEditor，本组件 onMounted 紧随其后，记录创建所用内容
let createdHtml: string | undefined
onMounted(() => {
  createdHtml = valueHtml.value
})

/**
 * 处理 Created 事件。
 *
 * @param editor - 编辑器实例
 * @since 1.0.0
 */
const handleCreated = (editor: IDomEditor) => {
  editorRef.value = editor
  // onCreated 为异步触发：期间 modelValue 若已变化，内层 watch 因实例未就绪丢弃了 setHtml，这里补同步一次；
  // 初值未变化时不调用 setHtml，避免写入撤销栈、抢占焦点和多余的 change
  if (createdHtml !== undefined && valueHtml.value !== createdHtml) {
    editor.setHtml(valueHtml.value)
  }
}

/**
 * 编辑器配置。
 *
 * @since 1.0.0
 */
const editorConfig = computed((): IEditorConfig => {
  return merge(
    {
      placeholder: '请输入内容...',
      readOnly: props.readonly,
      /**
       * 使用自定义样式展示提示信息。
       *
       * @param s - 输入文本
       * @param t - 国际化翻译函数
       * @since 1.0.0
       */
      customAlert: (s: string, t: string) => {
        switch (t) {
          case 'success':
            ElMessage.success(s)
            break
          case 'info':
            ElMessage.info(s)
            break
          case 'warning':
            ElMessage.warning(s)
            break
          case 'error':
            ElMessage.error(s)
            break
          default:
            ElMessage.info(s)
            break
        }
      },
      autoFocus: false,
      scroll: true,
      EXTEND_CONF: {
        mentionConfig: {
          /**
           * 显示对话框。
           *
           * @since 1.0.0
           */
          showModal: () => {},
          /**
           * 隐藏对话框。
           *
           * @since 1.0.0
           */
          hideModal: () => {}
        }
      },
      MENU_CONF: {
        ['uploadImage']: {
          // 单个文件的最大体积限制，默认为 2M
          maxFileSize: 10 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 100,
          // 选择文件时的类型限制，默认为 ['image/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['image/*'],

          /**
           * 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest。
           *
           * @param file - 文件对象
           * @param insertFn - 插入内容的回调
           * @since 1.0.0
           */
          async customUpload(file: File, insertFn: InsertFnType) {
            try {
              const url = props.uploadImage
                ? await props.uploadImage(file)
                : await imageHttpRequest({
                    file: file as any,
                    /**
                     * 更新文件上传进度。
                     *
                     * @since 1.0.0
                     */
                    onProgress: () => {},
                    /**
                     * 处理上传成功后返回的文件信息。
                     *
                     * @since 1.0.0
                     */
                    onSuccess: () => {},
                    /**
                     * 处理上传失败并恢复交互状态。
                     *
                     * @since 1.0.0
                     */
                    onError: () => {}
                  } as any).then((res: any) => res.data?.data || res.data)
              // 兼容前端直连上传和后端上传两种模式的返回格式（res.data?.data || res.data）
              insertFn(url, 'image', url)
            } catch (error: any) {
              ElMessage.error(error.msg || '图片上传失败')
              console.error('Upload error:', error)
            }
          }
        },
        ['uploadVideo']: {
          // 单个文件的最大体积限制，默认为 10M
          maxFileSize: 1024 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 10,
          // 选择文件时的类型限制，默认为 ['video/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['video/*'],

          /**
           * 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest。
           *
           * @param file - 文件对象
           * @param insertFn - 插入内容的回调
           * @since 1.0.0
           */
          async customUpload(file: File, insertFn: InsertVideoFnType) {
            try {
              const url = props.uploadVideo
                ? await props.uploadVideo(file)
                : await videoHttpRequest({
                    file: file as any,
                    /**
                     * 更新文件上传进度。
                     *
                     * @since 1.0.0
                     */
                    onProgress: () => {},
                    /**
                     * 处理上传成功后返回的文件信息。
                     *
                     * @since 1.0.0
                     */
                    onSuccess: () => {},
                    /**
                     * 处理上传失败并恢复交互状态。
                     *
                     * @since 1.0.0
                     */
                    onError: () => {}
                  } as any).then((res: any) => res.data?.data || res.data)
              // 兼容前端直连上传和后端上传两种模式的返回格式（res.data?.data || res.data）
              // 上传的视频没有封面，封面地址传空
              insertFn(url, '')
            } catch (error: any) {
              ElMessage.error(error.msg || '视频上传失败')
              console.error('Upload error:', error)
            }
          }
        }
      },
      uploadImgShowBase64: true
    },
    props.editorConfig || {}
  )
})

const editorStyle = computed(() => {
  return {
    height: isNumber(props.height) ? `${props.height}px` : props.height,
    width: '100%'
  }
})

/**
 * 同步用户修改后的值。
 *
 * @param editor - 编辑器实例
 * @since 1.0.0
 */
const handleChange = (editor: IDomEditor) => {
  emit('change', editor)
}

// 组件销毁时，及时销毁编辑器
onBeforeUnmount(() => {
  const editor = unref(editorRef.value)

  // 销毁，并移除 editor
  editor?.destroy()
})

/**
 * 读取 EditorRef 信息。
 *
 * @returns  EditorRef 信息
 * @since 1.0.0
 */
const getEditorRef = async (): Promise<IDomEditor> => {
  await nextTick()
  return unref(editorRef.value) as IDomEditor
}

defineExpose({
  getEditorRef
})
</script>

<template>
  <div class="w-full min-w-0 border-1 border-solid border-[var(--el-border-color)] z-10">
    <!-- 工具栏 -->
    <Toolbar
      :editor="editorRef"
      :editorId="editorId"
      class="border-0 b-b-1 border-solid border-[var(--el-border-color)]"
    />
    <!-- 编辑器 -->
    <Editor
      v-model="valueHtml"
      :defaultConfig="editorConfig"
      :editorId="editorId"
      :style="editorStyle"
      @on-change="handleChange"
      @on-created="handleCreated"
    />
  </div>
</template>

<style src="@wangeditor-next/editor/dist/css/style.css"></style>
