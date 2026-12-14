import { getTenantFile, tenantFilePath } from '@/api/infra/file'
import download from '@/utils/download'
import { ref, watch } from 'vue'

/**
 * 将受保护的文件转成页面内临时地址。切换记录或组件卸载时释放，禁止将其写回业务数据。
 *
 * @param sources 当前显示的原始文件地址
 * @returns 按原始地址查找用于显示的地址
 * @since 1.0.0
 */
export const useTenantFile = (sources: () => (string | undefined)[]) => {
  const objects = ref(new Map<string, string>())
  watch(
    sources,
    (urls, _, onCleanup) => {
      let active = true
      onCleanup(() => {
        active = false
        objects.value.forEach((url) => URL.revokeObjectURL(url))
        objects.value.clear()
      })
      for (const url of new Set(urls)) {
        if (!url || !tenantFilePath(url)) continue
        getTenantFile(url)
          .then((blob) => {
            if (active && blob) objects.value.set(url, URL.createObjectURL(blob))
          })
          .catch(() => {
            // 请求层已提示失败，保持空地址以显示头像或缩略图的占位内容。
            if (active) objects.value.delete(url)
          })
      }
    },
    { immediate: true }
  )
  return (url = '') => (tenantFilePath(url) ? (objects.value.get(url) ?? '') : url)
}

/**
 * 受保护的文件先鉴权再下载，其他链接沿用浏览器下载行为。
 *
 * @param event 下载链接点击事件
 * @param file 文件名与原始地址
 * @since 1.0.0
 */
export const downloadTenantFile = async (
  event: MouseEvent,
  file: { url?: string; name: string }
) => {
  if (!file.url || !tenantFilePath(file.url)) return
  event.preventDefault()
  const blob = await getTenantFile(file.url)
  if (blob) download.file(blob, file.name)
}

/**
 * 打印窗口无法携带请求头，先取得受保护的图片，仅读入当前预览，不回写文件地址。
 *
 * @param url 图片原始地址
 * @returns 可直接显示的图片地址，外部图片保留原地址
 * @since 1.0.0
 */
export const loadTenantImage = async (url: string): Promise<string> => {
  const blob = await getTenantFile(url)
  if (!blob) return url
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(String(reader.result))
    reader.onerror = () => reject(reader.error)
    reader.readAsDataURL(blob)
  })
}
