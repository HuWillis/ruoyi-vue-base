<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="80px"
    >
      <el-form-item label="上级部门" prop="parentId">
        <el-tree-select
          v-model="formData.parentId"
          :data="deptTree"
          :props="defaultProps"
          check-strictly
          default-expand-all
          placeholder="请选择上级部门"
          node-key="id"
        />
      </el-form-item>
      <el-form-item label="部门名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入部门名称" />
      </el-form-item>
      <el-form-item label="显示排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" controls-position="right" />
      </el-form-item>
      <el-form-item label="负责人" prop="leaderUserId">
        <el-select v-model="formData.leaderUserId" clearable placeholder="请输入负责人">
          <el-option
            v-for="item in userList"
            :key="item.id"
            :label="item.nickname"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="formData.phone" maxlength="11" placeholder="请输入联系电话" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="formData.email" maxlength="50" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="formData.status" clearable placeholder="请选择状态">
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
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
import { validateForSubmit } from '@/utils/formRules'
import { defaultProps, parentOptions, type ParentOption } from '@/utils/tree'
import * as DeptApi from '@/api/system/dept'
import * as UserApi from '@/api/system/user'
import { CommonStatusEnum } from '@/utils/constants'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({ name: 'SystemDeptForm' })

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
 * 当前编辑的表单数据。
 *
 * @since 1.0.0
 */
type DeptDraft = Omit<DeptApi.DeptSaveVO, 'sort'> & { id?: EntityId; sort?: number }

/** 新建时排序留空，避免把尚未填写的值当作 0 提交。 */
const emptyDraft = (): DeptDraft => ({ name: '', status: CommonStatusEnum.ENABLE })
const formData = ref(emptyDraft())
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = reactive<FormRules>({
  parentId: [{ required: true, message: '上级部门不能为空', trigger: 'blur' }],
  name: [{ required: true, message: '部门名称不能为空', trigger: 'blur' }],
  sort: [{ required: true, message: '显示排序不能为空', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'blur' }]
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref<FormInstance>()
/**
 * 可见的上级部门。仅在当前用户可见顶层或还没有部门时提供顶级选项。
 *
 * @since 1.0.0
 */
const deptTree = ref<ParentOption[]>([])
/**
 * 用户列表。
 *
 * @since 1.0.0
 */
const userList = ref<UserApi.UserVO[]>([])

/**
 * 并行加载部门详情、负责人和可见上级。任一请求失败时关闭弹窗，避免保存残缺数据。
 *
 * @param type - 新增或编辑模式
 * @param id - 要编辑的部门编号，新增时省略
 * @returns 数据就绪或已有加载请求时完成
 * @throws 任一查询失败时透传请求异常
 * @since 1.0.0
 */
const open = async (type: string, id?: EntityId) => {
  if (formLoading.value) return
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  formLoading.value = true
  try {
    const [dept, users, departments] = await Promise.all([
      id != null ? DeptApi.getDept(id) : undefined,
      UserApi.getSimpleUserList(),
      DeptApi.getSimpleDeptList()
    ])
    if (id != null && !dept) {
      dialogVisible.value = false
      message.error('部门不存在或已不可见，请刷新列表')
      return
    }
    if (dept) {
      const { id, name, parentId, sort, status, leaderUserId, phone, email } = dept
      formData.value = { id, name, parentId, sort, status, leaderUserId, phone, email }
    }
    userList.value = users
    const options = parentOptions(departments, id)
    // 无部门或可访问顶层时才展示根选项。判断依据是权限过滤后的原始列表。
    const showRoot =
      departments.length === 0 || departments.some((item) => String(item.parentId) === '0')
    deptTree.value = showRoot ? [{ id: 0, name: '顶级部门', children: options }] : options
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
    const data = { ...fields, sort }
    if (formType.value === 'create') {
      await DeptApi.createDept(data)
      message.success(t('common.createSuccess'))
    } else {
      if (id == null) throw new Error('缺少待编辑的部门编号')
      await DeptApi.updateDept({ ...data, id })
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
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
  formData.value = emptyDraft()
  formRef.value?.clearValidate()
}
</script>
