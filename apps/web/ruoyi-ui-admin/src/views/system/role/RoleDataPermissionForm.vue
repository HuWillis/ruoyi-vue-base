<template>
  <Dialog v-model="dialogVisible" title="数据权限" width="800">
    <el-form ref="formRef" v-loading="formLoading" :model="formData" label-width="80px">
      <el-form-item label="角色名称">
        <el-tag>{{ formData.name }}</el-tag>
      </el-form-item>
      <el-form-item label="角色标识">
        <el-tag>{{ formData.code }}</el-tag>
      </el-form-item>
      <el-form-item label="权限范围">
        <el-select v-model="formData.dataScope">
          <el-option
            v-for="item in getIntDictOptions(DICT_TYPE.SYSTEM_DATA_SCOPE)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <el-form-item
      v-if="formData.dataScope === SystemDataScopeEnum.DEPT_CUSTOM"
      label="部门范围"
      label-width="80px"
    >
      <el-card class="w-full h-400px !overflow-y-scroll" shadow="never">
        <template #header>
          全选/全不选:
          <el-switch
            v-model="treeNodeAll"
            active-text="是"
            inactive-text="否"
            inline-prompt
            @change="handleCheckedTreeNodeAll()"
          />
          全部展开/折叠:
          <el-switch
            v-model="deptExpand"
            active-text="展开"
            inactive-text="折叠"
            inline-prompt
            @change="handleCheckedTreeExpand"
          />
          父子联动(选中父节点，自动选择子节点):
          <el-switch v-model="checkStrictly" active-text="是" inactive-text="否" inline-prompt />
        </template>
        <el-tree
          ref="treeRef"
          :check-strictly="!checkStrictly"
          :data="deptOptions"
          :props="defaultProps"
          default-expand-all
          empty-text="加载中，请稍后"
          node-key="id"
          show-checkbox
        />
      </el-card>
    </el-form-item>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { defaultProps, handleTree } from '@/utils/tree'
import { SystemDataScopeEnum } from '@/utils/constants'
import * as RoleApi from '@/api/system/role'
import * as DeptApi from '@/api/system/dept'
import * as PermissionApi from '@/api/system/permission'

defineOptions({ name: 'SystemRoleDataPermissionForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 加载或提交表单时阻止重复操作。
 *
 * @since 1.0.0
 */
const formLoading = ref(false)
/**
 * 当前编辑的表单数据。
 *
 * @since 1.0.0
 */
const formData = reactive({
  id: undefined as EntityId | undefined,
  name: '',
  code: '',
  dataScope: undefined as number | undefined,
  dataScopeDeptIds: []
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()
/**
 * 部门树形结构。
 *
 * @since 1.0.0
 */
const deptOptions = ref<any[]>([])
/**
 * 展开/折叠。
 *
 * @since 1.0.0
 */
const deptExpand = ref(true)
/**
 * 菜单树组件 Ref。
 *
 * @since 1.0.0
 */
const treeRef = ref()
/**
 * 全选/全不选。
 *
 * @since 1.0.0
 */
const treeNodeAll = ref(false)
/**
 * 是否严格模式，即父子不关联。
 *
 * @since 1.0.0
 */
const checkStrictly = ref(true)

/**
 * 打开当前面板并准备展示数据。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const open = async (row: RoleApi.RoleVO) => {
  dialogVisible.value = true
  resetForm()
  // 加载 Dept 列表。注意，必须放在前面，不然下面 setChecked 没数据节点
  deptOptions.value = handleTree(await DeptApi.getSimpleDeptList())
  formData.id = row.id
  formData.name = row.name
  formData.code = row.code
  formData.dataScope = row.dataScope
  await nextTick()
  // 需要在 DOM 渲染完成后，再设置选中状态
  row.dataScopeDeptIds?.forEach((deptId: EntityId): void => {
    treeRef.value.setChecked(deptId, true, false)
  })
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
/**
 * 校验并提交表单。
 *
 * @since 1.0.0
 */
const submitForm = async () => {
  formLoading.value = true
  try {
    const data = {
      roleId: formData.id!,
      dataScope: formData.dataScope!,
      dataScopeDeptIds:
        formData.dataScope !== SystemDataScopeEnum.DEPT_CUSTOM
          ? []
          : (treeRef.value.getCheckedKeys(false) as EntityId[])
    }
    await PermissionApi.assignRoleDataScope(data)
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    // 发送操作成功的事件
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/**
 * 恢复表单初始值并清除校验提示。
 *
 * @since 1.0.0
 */
const resetForm = () => {
  // 重置选项
  treeNodeAll.value = false
  deptExpand.value = true
  checkStrictly.value = true
  Object.assign(formData, {
    id: undefined,
    name: '',
    code: '',
    dataScope: undefined,
    dataScopeDeptIds: []
  })
  treeRef.value?.setCheckedNodes([])
  formRef.value?.resetFields()
}

/**
 * 全选/全不选。
 *
 * @since 1.0.0
 */
const handleCheckedTreeNodeAll = () => {
  treeRef.value.setCheckedNodes(treeNodeAll.value ? deptOptions.value : [])
}

/**
 * 展开/折叠全部。
 *
 * @since 1.0.0
 */
const handleCheckedTreeExpand = () => {
  const nodes = treeRef.value?.store.nodesMap
  for (let node in nodes) {
    if (nodes[node].expanded === deptExpand.value) {
      continue
    }
    nodes[node].expanded = deptExpand.value
  }
}
</script>
