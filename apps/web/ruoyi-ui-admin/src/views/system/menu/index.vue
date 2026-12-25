<template>
  <doc-alert title="功能权限" url="https://doc.iocoder.cn/resource-permission" />
  <doc-alert title="菜单路由" url="https://doc.iocoder.cn/vue3/route/" />

  <!-- 搜索工作栏 -->
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="菜单名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入菜单名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select
          v-model="queryParams.status"
          class="!w-240px"
          clearable
          placeholder="请选择菜单状态"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
        <el-button
          v-hasPermi="['system:menu:create']"
          plain
          type="primary"
          @click="openForm('create')"
        >
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button plain type="danger" @click="toggleExpandAll">
          <Icon class="mr-5px" icon="ep:sort" />
          展开/折叠
        </el-button>
        <el-button plain @click="refreshMenu">
          <Icon class="mr-5px" icon="ep:refresh" />
          刷新菜单缓存
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-auto-resizer>
      <template #default="{ width }">
        <el-table-v2
          v-model:expanded-row-keys="expandedRowKeys"
          :columns="columns"
          :data="list"
          :expand-column-key="String(columns[0].key)"
          :height="1000"
          :width="width"
          fixed
          row-key="id"
        />
      </template>
    </el-auto-resizer>
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <MenuForm ref="formRef" :platform="platform" @success="getList" />
</template>
<script lang="tsx" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { handleTree } from '@/utils/tree'
import * as MenuApi from '@/api/system/menu'
import { isPlatformTenant } from '@/api/system/tenant'
import { MenuVO } from '@/api/system/menu'
import MenuForm from './MenuForm.vue'
import DictTag from '@/components/DictTag/src/DictTag.vue'
import { Icon } from '@/components/Icon'
import { ElButton, TableV2FixedDir, ElSwitch, type Column } from 'element-plus'
import { checkPermi } from '@/utils/permission'
import { CommonStatusEnum, SystemMenuTypeEnum } from '@/utils/constants'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import type { VNode } from 'vue'

defineOptions({ name: 'SystemMenu' })

/**
 * 普通租户仅可调整标准菜单的展示属性。
 *
 * @since 1.0.0
 */
const platform = ref(false)
const canManageRoute = (menu: MenuVO) => platform.value || menu.tenantNavigation

// 虚拟列表表格（Column<T> 的 T 为单元格数据 cellData 的类型，各列取自 MenuVO 不同字段）
const columns: Column<MenuVO[keyof MenuVO]>[] = [
  {
    key: 'name',
    title: '菜单名称',
    dataKey: 'name',
    width: 250,
    fixed: TableV2FixedDir.LEFT
  },
  {
    key: 'icon',
    title: '图标',
    dataKey: 'icon',
    width: 100,
    align: 'center',
    /**
     * 根据单元格内容渲染表格列。
     *
     * @returns 当前单元格的渲染内容
     * @since 1.0.0
     */
    cellRenderer: ({ cellData: icon }) => (
      <Icon icon={typeof icon === 'string' ? icon : undefined} />
    )
  },
  {
    key: 'sort',
    title: '排序',
    dataKey: 'sort',
    width: 60
  },
  {
    key: 'permission',
    title: '权限标识',
    dataKey: 'permission',
    width: 300
  },
  {
    key: 'component',
    title: '组件路径',
    dataKey: 'component',
    width: 500
  },
  {
    key: 'componentName',
    title: '组件名称',
    dataKey: 'componentName',
    width: 200
  },
  {
    key: 'status',
    title: '状态',
    dataKey: 'status',
    width: 60,
    fixed: TableV2FixedDir.RIGHT,
    /**
     * 根据单元格内容渲染表格列。
     *
     * @returns 当前单元格的渲染内容
     * @since 1.0.0
     */
    cellRenderer: ({ rowData }) => {
      // 检查权限
      if (!canManageRoute(rowData) || !checkPermi(['system:menu:update'])) {
        return <DictTag type={DICT_TYPE.COMMON_STATUS} value={rowData.status} />
      }

      // 如果有权限，渲染 ElSwitch
      return (
        <ElSwitch
          v-model={rowData.status}
          active-value={CommonStatusEnum.ENABLE}
          inactive-value={CommonStatusEnum.DISABLE}
          loading={menuStatusUpdating.has(rowData.id)}
          class="ml-4px"
          beforeChange={() => saveMenuStatus(rowData)}
        />
      )
    }
  },
  {
    key: 'operations',
    title: '操作',
    align: 'center',
    width: 160,
    fixed: TableV2FixedDir.RIGHT,
    /**
     * 根据单元格内容渲染表格列。
     *
     * @returns 当前单元格的渲染内容
     * @since 1.0.0
     */
    cellRenderer: ({ rowData }) => {
      // 定义按钮列表
      const buttons: VNode[] = []

      // 检查权限并添加按钮
      if (checkPermi(['system:menu:update'])) {
        buttons.push(
          <ElButton key="edit" link type="primary" onClick={() => openForm('update', rowData.id)}>
            修改
          </ElButton>
        )
      }
      if (rowData.type !== SystemMenuTypeEnum.BUTTON && checkPermi(['system:menu:create'])) {
        buttons.push(
          <ElButton
            key="create"
            link
            type="primary"
            onClick={() => openForm('create', undefined, rowData.id)}
          >
            新增
          </ElButton>
        )
      }
      if (canManageRoute(rowData) && checkPermi(['system:menu:delete'])) {
        buttons.push(
          <ElButton key="delete" link type="danger" onClick={() => handleDelete(rowData.id)}>
            删除
          </ElButton>
        )
      }
      // 如果没有权限，返回空内容（cellRenderer 需返回 VNode）
      if (buttons.length === 0) {
        return <></>
      }
      // 渲染按钮列表
      return <>{buttons}</>
    }
  }
]

const { wsCache } = useCache()
const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(true)
/**
 * 当前页展示的数据列表。
 *
 * @since 1.0.0
 */
const list = ref<MenuVO[]>([])
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  name: undefined,
  status: undefined
})
/**
 * 查询表单实例，用于重置筛选条件。
 *
 * @since 1.0.0
 */
const queryFormRef = ref()
/**
 * 是否展开，默认全部折叠。
 *
 * @since 1.0.0
 */
const isExpandAll = ref(false)

/**
 * 添加展开行控制。
 *
 * @since 1.0.0
 */
const expandedRowKeys = ref<EntityId[]>([])

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    const data = await MenuApi.getMenuList(queryParams)
    list.value = handleTree(data)
  } finally {
    loading.value = false
  }
}

/**
 * 按当前筛选条件重新查询列表。
 *
 * @since 1.0.0
 */
const handleQuery = () => {
  getList()
}

/**
 * 清空筛选条件并重新查询。
 *
 * @since 1.0.0
 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()
/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param id - 记录编号
 * @param parentId - 上级节点编号
 * @since 1.0.0
 */
const openForm = (type: string, id?: EntityId, parentId?: EntityId) => {
  formRef.value.open(type, id, parentId)
}

/**
 * 展开/折叠操作。
 *
 * @since 1.0.0
 */
const toggleExpandAll = () => {
  if (!isExpandAll.value) {
    // 展开所有
    expandedRowKeys.value = list.value.map((item) => item.id)
  } else {
    // 折叠所有
    expandedRowKeys.value = []
  }
  isExpandAll.value = !isExpandAll.value
}

/**
 * 刷新菜单缓存按钮操作。
 *
 * @since 1.0.0
 */
const refreshMenu = async () => {
  try {
    await message.confirm('即将更新缓存刷新浏览器！', '刷新菜单缓存')
    // 清空，从而触发刷新
    wsCache.delete(CACHE_KEY.USER)
    wsCache.delete(CACHE_KEY.ROLE_ROUTERS)
    // 刷新浏览器
    location.reload()
  } catch {}
}

/**
 * 确认后删除选中的记录。
 *
 * @param id - 记录编号
 * @since 1.0.0
 */
const handleDelete = async (id: EntityId) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await MenuApi.deleteMenu(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 正在保存的菜单编号，互不阻塞其他行。 */
const menuStatusUpdating = reactive(new Set<EntityId>())

/**
 * 由开关在切换前调用。服务端保存成功后才允许更新行状态，失败时保留原值并允许重试。
 *
 * @param menu - 当前菜单行
 * @returns 保存成功时返回 true，同一行重复提交返回 false
 * @throws 保存失败时透传请求异常，开关取消本次切换
 * @since 1.0.0
 */
const saveMenuStatus = async (menu: MenuVO) => {
  if (menuStatusUpdating.has(menu.id)) return false
  menuStatusUpdating.add(menu.id)
  try {
    const status =
      menu.status === CommonStatusEnum.ENABLE ? CommonStatusEnum.DISABLE : CommonStatusEnum.ENABLE
    const saved = await MenuApi.updateMenu({ ...MenuApi.toMenuUpdate(menu), status })
    if (saved) wsCache.delete(CACHE_KEY.ROLE_ROUTERS)
    return saved
  } finally {
    menuStatusUpdating.delete(menu.id)
  }
}

/** 初始化 **/
onMounted(async () => {
  platform.value = await isPlatformTenant()
  await getList()
})
</script>
