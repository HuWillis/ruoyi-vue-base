<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-alert
        v-if="presentationOnly"
        title="仅修改本租户的展示设置，权限和路由由平台维护"
        type="info"
        :closable="false"
      />
      <el-form-item v-if="!presentationOnly" label="上级菜单">
        <el-tree-select
          v-model="formData.parentId"
          :data="menuTree"
          :default-expanded-keys="[0]"
          :props="defaultProps"
          check-strictly
          node-key="id"
        />
      </el-form-item>
      <el-form-item label="菜单名称" prop="name">
        <el-input v-model="formData.name" clearable placeholder="请输入菜单名称" />
      </el-form-item>
      <el-form-item v-if="!presentationOnly" label="菜单类型" prop="type">
        <el-radio-group v-model="formData.type">
          <el-radio-button v-for="dict in menuTypes" :key="dict.label" :value="dict.value">
            {{ dict.label }}
          </el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="formData.type !== 3" label="菜单图标">
        <IconSelect v-model="formData.icon" clearable />
      </el-form-item>
      <el-form-item v-if="!presentationOnly && formData.type !== 3" label="路由地址" prop="path">
        <template #label>
          <Tooltip
            message="访问的路由地址，如：`user`。如需外网地址时，则以 `http(s)://` 开头"
            title="路由地址"
          />
        </template>
        <el-input v-model="formData.path" clearable placeholder="请输入路由地址" />
      </el-form-item>
      <el-form-item
        v-if="!presentationOnly && formData.type === 2"
        label="组件地址"
        prop="component"
      >
        <el-input v-model="formData.component" clearable placeholder="例如说：system/user/index" />
      </el-form-item>
      <el-form-item
        v-if="!presentationOnly && formData.type === 2"
        label="组件名字"
        prop="componentName"
      >
        <el-input v-model="formData.componentName" clearable placeholder="例如说：SystemUser" />
      </el-form-item>
      <el-form-item v-if="props.platform && formData.type !== 1" label="权限标识" prop="permission">
        <template #label>
          <Tooltip
            message="Controller 方法上的权限字符，如：@PreAuthorize(`@ss.hasPermission('system:user:list')`)"
            title="权限标识"
          />
        </template>
        <el-input v-model="formData.permission" clearable placeholder="请输入权限标识" />
      </el-form-item>
      <el-form-item label="显示排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" clearable controls-position="right" />
      </el-form-item>
      <el-form-item v-if="!presentationOnly" label="菜单状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.label"
            :value="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="formData.type !== 3" label="显示状态" prop="visible">
        <template #label>
          <Tooltip message="选择隐藏时，路由将不会出现在侧边栏，但仍然可以访问" title="显示状态" />
        </template>
        <el-radio-group v-model="formData.visible">
          <el-radio key="true" :value="true" border>显示</el-radio>
          <el-radio key="false" :value="false" border>隐藏</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        v-if="!presentationOnly && formData.type !== 3"
        label="总是显示"
        prop="alwaysShow"
      >
        <template #label>
          <Tooltip
            message="选择不是时，当该菜单只有一个子菜单时，不展示自己，直接展示子菜单"
            title="总是显示"
          />
        </template>
        <el-radio-group v-model="formData.alwaysShow">
          <el-radio key="true" :value="true" border>总是</el-radio>
          <el-radio key="false" :value="false" border>不是</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        v-if="!presentationOnly && formData.type === 2"
        label="缓存状态"
        prop="keepAlive"
      >
        <template #label>
          <Tooltip
            message="选择缓存时，则会被 `keep-alive` 缓存，必须填写「组件名称」字段"
            title="缓存状态"
          />
        </template>
        <el-radio-group v-model="formData.keepAlive">
          <el-radio key="true" :value="true" border>缓存</el-radio>
          <el-radio key="false" :value="false" border>不缓存</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import type { FormInstance } from 'element-plus'
import * as MenuApi from '@/api/system/menu'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { CommonStatusEnum, SystemMenuTypeEnum } from '@/utils/constants'
import { validateForSubmit } from '@/utils/formRules'
import { defaultProps, parentOptions, type ParentOption } from '@/utils/tree'

defineOptions({ name: 'SystemMenuForm' })

const { wsCache } = useCache()
const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 对话框标题。
 *
 * @since 1.0.0
 */
const dialogTitle = ref('')
/**
 * 加载或提交表单时阻止重复操作。
 *
 * @since 1.0.0
 */
const formLoading = ref(false)
/**
 * 当前表单的操作类型。
 *
 * @since 1.0.0
 */
const formType = ref('')
/**
 * 平台可以维护标准菜单，普通租户只能改标准菜单的展示属性或维护自己的导航。
 *
 * @since 1.0.0
 */
const props = defineProps<{ platform: boolean }>()
const presentationOnly = ref(false)
const menuTypes = computed(() =>
  getIntDictOptions(DICT_TYPE.SYSTEM_MENU_TYPE).filter((item) => props.platform || item.value !== 3)
)

/** 新增菜单没有编号，用户填写前排序可以为空。 */
type MenuDraft = Omit<MenuApi.MenuSaveVO, 'sort'> & { id?: EntityId; sort?: number }

/** 新建时排序留空，避免把尚未填写的值当作 0 提交。 */
const emptyDraft = (): MenuDraft => ({
  name: '',
  permission: '',
  type: SystemMenuTypeEnum.DIR,
  parentId: 0,
  path: '',
  icon: '',
  component: '',
  componentName: '',
  status: CommonStatusEnum.ENABLE,
  visible: true,
  keepAlive: true,
  alwaysShow: true
})
const formData = ref(emptyDraft())
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = reactive({
  name: [{ required: true, message: '菜单名称不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '菜单类型不能为空', trigger: 'blur' }],
  sort: [{ required: true, message: '菜单顺序不能为空', trigger: 'blur' }],
  path: [{ required: true, message: '路由地址不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'blur' }]
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref<FormInstance>()

/**
 * 打开菜单编辑器。普通租户修改标准菜单时只开放展示属性，不提供移动入口。
 *
 * @param type - 新增或编辑模式
 * @param id - 要编辑的菜单编号，新增时省略
 * @param parentId - 从上级菜单发起新增时预选的父级编号
 * @returns 表单就绪或已有加载请求时完成
 * @throws 详情或上级列表加载失败时关闭弹窗并透传请求异常
 * @since 1.0.0
 */
const open = async (type: string, id?: EntityId, parentId?: EntityId) => {
  if (formLoading.value) return
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  presentationOnly.value = !props.platform && id !== undefined
  if (parentId) {
    formData.value.parentId = parentId
  }
  formLoading.value = true
  try {
    if (id != null) {
      const menu = await MenuApi.getMenu(id)
      if (!menu) {
        dialogVisible.value = false
        message.error('菜单不存在或已不可见，请刷新列表')
        return
      }
      const { tenantNavigation, createTime: _createTime, ...fields } = menu
      presentationOnly.value = !props.platform && !tenantNavigation
      formData.value = fields
    }
    // 租户只修改平台菜单的展示信息时无需加载父级选项。
    if (!presentationOnly.value) await getTree(id)
  } catch (error) {
    dialogVisible.value = false
    throw error
  } finally {
    formLoading.value = false
  }
}
defineExpose({ open })

/**
 * 保存成功后通知父页面刷新列表。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success'])
/**
 * 校验并保存。校验或保存失败时保留当前输入，允许修正后重试。
 *
 * @returns 校验未通过时停止提交，保存成功时关闭面板并通知父页面
 * @throws 编辑编号缺失、校验器异常或保存请求失败时向上抛出
 * @since 1.0.0
 */
const submitForm = async () => {
  if (!formRef.value || formLoading.value) return
  // 校验本身也是异步操作，等待期间再次提交不能触发第二次保存。
  formLoading.value = true
  try {
    if (!(await validateForSubmit(formRef.value)) || !dialogVisible.value) return
    const { id, sort, ...fields } = formData.value
    if (sort == null) return
    const isRoute =
      fields.type === SystemMenuTypeEnum.DIR || fields.type === SystemMenuTypeEnum.MENU
    if (!presentationOnly.value && isRoute && !isExternal(fields.path)) {
      const isRoot = String(fields.parentId) === '0'
      if (isRoot !== fields.path.startsWith('/')) {
        message.error(isRoot ? '路径必须以 / 开头' : '路径不能以 / 开头')
        return
      }
    }
    const data = { ...fields, sort }
    if (formType.value === 'create') {
      await MenuApi.createMenu(data)
      message.success(t('common.createSuccess'))
    } else {
      if (id == null) throw new Error('缺少待编辑的菜单编号')
      await MenuApi.updateMenu({ ...data, id })
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 保存成功后才让下次路由加载读取最新授权，校验失败时保留缓存。
    wsCache.delete(CACHE_KEY.ROLE_ROUTERS)
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/**
 * 可选上级，根选项使用编号 0，按钮和正在编辑的分支不可选。
 *
 * @since 1.0.0
 */
const menuTree = ref<ParentOption[]>([])
/**
 * 加载可选上级，按钮不能作为父菜单。
 *
 * @param id - 编辑中的菜单编号，新增时省略
 * @returns 上级选项装载完成，未找到可选菜单时只显示根选项
 * @throws 菜单查询失败时透传请求异常
 * @since 1.0.0
 */
const getTree = async (id?: EntityId) => {
  menuTree.value = []
  const menus = await MenuApi.getSimpleMenusList()
  const parents = menus.filter((item) => item.type !== SystemMenuTypeEnum.BUTTON)
  menuTree.value = [{ id: 0, name: '主类目', children: parentOptions(parents, id) }]
}

/**
 * 恢复表单初始值并清除校验提示。
 *
 * @since 1.0.0
 */
const resetForm = () => {
  formData.value = emptyDraft()
  formRef.value?.clearValidate()
}

/**
 * 判断 path 是不是外部的 HTTP 等链接。
 *
 * @param path - 访问路径
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isExternal = (path: string) => {
  return /^(https?:|mailto:|tel:)/.test(path)
}
</script>
