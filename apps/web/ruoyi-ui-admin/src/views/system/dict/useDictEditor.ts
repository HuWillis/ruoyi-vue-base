import type { Ref } from 'vue'
import { useDictStore } from '@/store/modules/dict'
import { getTenantContext } from '@/utils/auth'

/**
 * 写入成功后刷新原租户字典，页面卸载不会丢失刷新，切换租户后不干扰新页面。
 *
 * @param tenantScope - 打开页面时的租户上下文
 * @returns 保存、删除或恢复默认展示后调用的刷新函数
 * @since 1.0.0
 */
export const useDictCacheRefresh = (tenantScope: string) => {
  const store = useDictStore()
  const message = useMessage()
  return () => {
    if (tenantScope !== getTenantContext().scope) return
    store.resetDict().catch(() => {
      message.warning('字典已保存，选项刷新失败。下次读取时将自动重试，也可刷新页面。')
    })
  }
}

/**
 * 将字典详情请求、校验和提交限定在本次打开的弹窗内。
 *
 * @param data - 当前弹窗的表单数据，标准项和新增记录可能没有租户主键
 * @param tenantScope - 保存请求绑定的租户上下文
 * @returns 弹窗显示与忙碌状态，以及加载、提交方法
 * @since 1.0.0
 */
export const useDictEditor = <T extends { id?: EntityId }>(data: Ref<T>, tenantScope: string) => {
  const refreshDictCache = useDictCacheRefresh(tenantScope)
  const dialogVisible = ref(false)
  const formLoading = ref(false)
  const message = useMessage()
  let session = 0
  let target: EntityId | undefined

  const isCurrent = (seq: number) => dialogVisible.value && seq === session

  const openEditor = async (id?: EntityId, load?: (id: EntityId) => Promise<T>) => {
    const seq = ++session
    target = id
    dialogVisible.value = true
    formLoading.value = false
    if (!load || id == null) return
    formLoading.value = true
    try {
      const detail = await load(id)
      if (!isCurrent(seq)) return
      if (!detail || detail.id !== id) {
        message.error('字典记录已变化，请重新查询后编辑')
        dialogVisible.value = false
        return
      }
      data.value = detail
    } catch {
      // 请求层已提示失败，关闭空表单以免误提交。
      if (isCurrent(seq)) dialogVisible.value = false
    } finally {
      if (seq === session) formLoading.value = false
    }
  }

  const submitEditor = async (
    validate: () => Promise<boolean>,
    save: (row: T) => Promise<void>
  ) => {
    const seq = session
    if (!isCurrent(seq) || formLoading.value) return
    formLoading.value = true
    try {
      if (!(await validate()) || !isCurrent(seq)) return
      if (data.value.id !== target) {
        message.error('字典记录已变化，请重新查询后编辑')
        return
      }
      await save(data.value)
      refreshDictCache()
      if (isCurrent(seq)) dialogVisible.value = false
    } finally {
      if (seq === session) formLoading.value = false
    }
  }

  onDeactivated(() => {
    dialogVisible.value = false
  })
  return { dialogVisible, formLoading, openEditor, submitEditor }
}
