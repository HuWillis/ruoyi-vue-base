import download from '@/utils/download'
import { Table } from '@/components/Table'
import type { TableExpose } from '@/components/Table'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { TableInstance } from 'element-plus'
import {
  computed,
  getCurrentScope,
  nextTick,
  onScopeDispose,
  reactive,
  ref,
  unref,
  watch
} from 'vue'
import type { TableColumn, TableProps, TableSetPropsType } from '@/components/Table/src/types'
import { useI18n } from '@/hooks/web/useI18n'

/**
 * 响应类型。
 *
 * @author HuWillis
 * @typeParam T - 输入数据的类型
 * @since 1.0.0
 */
interface ResponseType<T = any> {
  /**
   * 记录列表。
   *
   * @since 1.0.0
   */
  list: T[]
  /**
   * 满足查询条件的记录总数。
   *
   * @since 1.0.0
   */
  total?: number
}

/**
 * 表格组合函数使用的配置。
 *
 * @author HuWillis
 * @typeParam T - 输入数据的类型
 * @since 1.0.0
 */
interface UseTableConfig<T = any> {
  /**
   * 加载列表的接口。
   *
   * @since 1.0.0
   */
  getListApi: (option: any) => Promise<T>
  /**
   * 移除表格列表接口。
   *
   * @since 1.0.0
   */
  delListApi?: (option: any) => Promise<T>
  /**
   * 导出列表接口。
   *
   * @since 1.0.0
   */
  exportListApi?: (option: any) => Promise<T>
  /**
   * 返回数据格式配置。
   *
   * @since 1.0.0
   */
  response?: ResponseType
  /**
   * 默认传递的参数。
   *
   * @since 1.0.0
   */
  defaultParams?: Recordable
  /**
   * 组件接收的属性。
   *
   * @since 1.0.0
   */
  props?: TableProps
}

/**
 * 表格对象。
 *
 * @author HuWillis
 * @typeParam T - 输入数据的类型
 * @since 1.0.0
 */
interface TableObject<T = any> {
  /**
   * 每页显示的记录数。
   *
   * @since 1.0.0
   */
  pageSize: number
  /**
   * 当前分页。
   *
   * @since 1.0.0
   */
  currentPage: number
  /**
   * 满足查询条件的记录总数。
   *
   * @since 1.0.0
   */
  total: number
  /**
   * 表格列表。
   *
   * @since 1.0.0
   */
  tableList: T[]
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params: any
  /**
   * 是否正在加载。
   *
   * @since 1.0.0
   */
  loading: boolean
  /**
   * 导出加载状态。
   *
   * @since 1.0.0
   */
  exportLoading: boolean
  /**
   * 当前行。
   *
   * @since 1.0.0
   */
  currentRow: Nullable<T>
}

/**
 * 提供表信息。
 *
 * @typeParam T - 输入数据的类型
 * @param config - 配置选项
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useTable = <T = any>(config?: UseTableConfig<T>) => {
  // 在函数内获取 i18n，支持先 import 本模块、再安装 i18n / pinia
  const { t } = useI18n()

  const tableObject = reactive<TableObject<T>>({
    // 页数
    pageSize: 10,
    // 当前页
    currentPage: 1,
    // 总条数
    total: 10,
    // 表格数据
    tableList: [],
    // AxiosConfig 配置
    params: {
      ...(config?.defaultParams || {})
    },
    // 加载中
    loading: true,
    // 导出加载中
    exportLoading: false,
    // 当前行的数据
    currentRow: null
  })

  // 列表请求代次：只有最新一次 getList 可写入列表、总数及 loading，旧的慢请求不覆盖新结果
  let listRequest = 0
  // 最近一次 getList 的 Promise：删除后由页码 watch 发起的刷新，供 delData 等待
  let listPromise: Promise<void> | undefined
  // 所在组件作用域是否已销毁：销毁后不再发起请求、不再写入状态
  let disposed = false
  // 所在组件作用域销毁后作废进行中的请求，晚到的响应不再回写
  if (getCurrentScope()) {
    onScopeDispose(() => {
      disposed = true
      listRequest++
    })
  }

  const paramsObj = computed(() => {
    return {
      ...tableObject.params,
      pageSize: tableObject.pageSize,
      pageNo: tableObject.currentPage
    }
  })

  watch(
    () => tableObject.currentPage,
    () => {
      methods.getList()
    }
  )

  watch(
    () => tableObject.pageSize,
    () => {
      if (tableObject.currentPage === 1) {
        methods.getList()
      } else {
        // 当前页不为1时，只重置为第1页，由 currentPage 的 watch 负责请求，避免重复调用getList方法
        tableObject.currentPage = 1
      }
    }
  )

  // Table实例
  const tableRef = ref<typeof Table & TableExpose>()

  // ElTable实例
  const elTableRef = ref<TableInstance>()

  const register = (ref: typeof Table & TableExpose, elRef: TableInstance) => {
    tableRef.value = ref
    elTableRef.value = elRef
  }

  const getTable = async () => {
    await nextTick()
    const table = unref(tableRef)
    if (!table) {
      console.error('The table is not registered. Please use the register method to register')
    }
    return table
  }

  const delData = async (ids: string | number | string[] | number[]) => {
    // 去重后的删除数量，重复 id 不重复删除、不多算
    const uniqueIds: (string | number)[] =
      ids instanceof Array ? [...new Set<string | number>(ids)] : [ids]
    if (ids instanceof Array) {
      await Promise.all(
        uniqueIds.map(async (id: string | number) => {
          await (config?.delListApi && config?.delListApi(id))
        })
      )
    } else {
      await (config?.delListApi && config?.delListApi(ids))
    }
    // 删除完成前组件已销毁：不再提示成功、调整页码或刷新
    if (disposed) return
    ElMessage.success(t('common.delSuccess'))

    // 删除后当前页超出总页数时，收敛到删除后的最后一页
    const lastPage = Math.max(
      1,
      Math.ceil(Math.max(0, tableObject.total - uniqueIds.length) / tableObject.pageSize)
    )
    const targetPage = Math.min(tableObject.currentPage, lastPage)
    if (targetPage !== tableObject.currentPage) {
      // 页码变化由 currentPage 的 watch 发起刷新，这里只等待该次请求，避免重复请求
      tableObject.currentPage = targetPage
      await nextTick()
      await listPromise
    } else {
      await methods.getList()
    }
  }

  const methods = {
    /**
     * 按当前条件加载列表数据。
     *
     * @since 1.0.0
     */
    getList: (): Promise<void> => {
      // 作用域销毁后不再发起请求
      if (disposed) return Promise.resolve()
      const request = ++listRequest
      const run = async () => {
        tableObject.loading = true
        try {
          const res = await config?.getListApi(unref(paramsObj))
          // 已有更新的请求（或作用域已销毁）时，丢弃本次结果
          if (res && request === listRequest) {
            tableObject.tableList = (res as unknown as ResponseType).list
            tableObject.total = (res as unknown as ResponseType).total ?? 0
          }
        } finally {
          // 旧请求结束（含失败）不清除新请求的 loading
          if (request === listRequest) {
            tableObject.loading = false
          }
        }
      }
      listPromise = run()
      return listPromise
    },
    /**
     * 设置组件接收的属性。
     *
     * @param props - 组件接收的属性
     * @since 1.0.0
     */
    setProps: async (props: TableProps = {}) => {
      const table = await getTable()
      table?.setProps(props)
    },
    /**
     * 设置列配置。
     *
     * @param columnProps - 列属性
     * @since 1.0.0
     */
    setColumn: async (columnProps: TableSetPropsType[]) => {
      const table = await getTable()
      table?.setColumn(columnProps)
    },
    /**
     * 新版 Table 暴露的列增删方法：直接修改 Table 的源 columns 数组。
     *
     * @param column - 列配置
     * @param index - 当前位置索引
     * @since 1.0.0
     */
    addColumn: async (column: TableColumn, index?: number) => {
      const table = await getTable()
      table?.addColumn(column, index)
    },
    /**
     * 移除指定列。
     *
     * @param field - 绑定的数据字段
     * @since 1.0.0
     */
    delColumn: async (field: string) => {
      const table = await getTable()
      table?.delColumn(field)
    },
    /**
     * 读取 Selections 信息。
     *
     * @returns  Selections 信息
     * @since 1.0.0
     */
    getSelections: async () => {
      const table = await getTable()
      return (table?.selections || []) as T[]
    },
    /**
     * 获取 ElTable 实例；未注册时返回 undefined。
     *
     * @returns  ElTable 实例；未注册时返回 undefined
     * @since 1.0.0
     */
    getElTableExpose: async () => {
      await getTable()
      return unref(elTableRef)
    },
    /**
     * 按当前页码与查询参数重新获取数据。
     *
     * @since 1.0.0
     */
    refresh: (): Promise<void> => {
      return methods.getList()
    },
    /**
     * 与Search组件结合。
     *
     * @param data - 当前数据项
     * @since 1.0.0
     */
    setSearchParams: (data: Recordable) => {
      tableObject.params = Object.assign(tableObject.params, {
        pageSize: tableObject.pageSize,
        pageNo: 1,
        ...data
      })
      // 页码不等于1时更新页码重新获取数据，页码等于1时重新获取数据
      if (tableObject.currentPage !== 1) {
        tableObject.currentPage = 1
      } else {
        methods.getList()
      }
    },
    /**
     * 删除数据。
     *
     * @param ids - 编号集合
     * @param multiple - 多个
     * @param message - 提示内容
     * @since 1.0.0
     */
    delList: async (
      ids: string | number | string[] | number[],
      multiple: boolean,
      message = true
    ) => {
      const tableRef = await getTable()
      if (multiple) {
        if (!tableRef?.selections.length) {
          ElMessage.warning(t('common.delNoData'))
          return
        }
      }
      if (message) {
        ElMessageBox.confirm(t('common.delMessage'), t('common.confirmTitle'), {
          confirmButtonText: t('common.ok'),
          cancelButtonText: t('common.cancel'),
          type: 'warning'
        }).then(async () => {
          await delData(ids)
        })
      } else {
        await delData(ids)
      }
    },
    /**
     * 导出列表。
     *
     * @param fileName - 文件名
     * @since 1.0.0
     */
    exportList: async (fileName: string) => {
      tableObject.exportLoading = true
      ElMessageBox.confirm(t('common.exportMessage'), t('common.confirmTitle'), {
        confirmButtonText: t('common.ok'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      })
        .then(async () => {
          const res = await config?.exportListApi?.(unref(paramsObj) as unknown as T)
          if (res) {
            download.excel(res as unknown as Blob, fileName)
          }
        })
        .finally(() => {
          tableObject.exportLoading = false
        })
    }
  }

  config?.props && methods.setProps(config.props)

  return {
    register,
    elTableRef,
    tableObject,
    methods,
    // add by 芋艿：返回 tableMethods 属性，和 tableObject 更统一
    tableMethods: methods
  }
}
