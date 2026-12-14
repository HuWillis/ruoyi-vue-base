<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="分类名" prop="name">
        <el-input v-model="formData.name" placeholder="请输入分类名" />
      </el-form-item>
      <el-form-item label="分类标志" prop="code">
        <el-input v-model="formData.code" placeholder="请输入分类标志" />
      </el-form-item>
      <el-form-item label="分类描述" prop="description">
        <el-input v-model="formData.description" type="textarea" placeholder="请输入分类描述" />
      </el-form-item>
      <el-form-item label="分类状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :value="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="分类排序" prop="sort">
        <el-input-number
          v-model="formData.sort"
          placeholder="请输入分类排序"
          class="!w-1/1"
          :precision="0"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { getIntDictOptions, DICT_TYPE } from '@/utils/dict'
import { CategoryApi, CategoryVO } from '@/api/bpm/category'
import { CommonStatusEnum } from '@/utils/constants'

/** BPM 流程分类 表单 */
defineOptions({ name: 'CategoryForm' })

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
const formData = ref({
  id: undefined,
  name: undefined,
  code: undefined,
  description: undefined,
  status: CommonStatusEnum.ENABLE,
  sort: undefined
})
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = reactive({
  name: [{ required: true, message: '分类名不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '分类标志不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '分类状态不能为空', trigger: 'blur' }],
  sort: [{ required: true, message: '分类排序不能为空', trigger: 'blur' }]
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()

/**
 * 打开当前面板并准备展示数据。
 *
 * @param type - 类型标识
 * @param id - 记录编号
 * @since 1.0.0
 */
const open = async (type: string, id?: EntityId) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await CategoryApi.getCategory(id)
    } finally {
      formLoading.value = false
    }
  }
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
  // 校验表单
  await formRef.value.validate()
  // 提交请求
  formLoading.value = true
  try {
    const data = formData.value as unknown as CategoryVO
    if (formType.value === 'create') {
      await CategoryApi.createCategory(data)
      message.success(t('common.createSuccess'))
    } else {
      await CategoryApi.updateCategory(data)
      message.success(t('common.updateSuccess'))
    }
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
  formData.value = {
    id: undefined,
    name: undefined,
    code: undefined,
    description: undefined,
    status: CommonStatusEnum.ENABLE,
    sort: undefined
  }
  formRef.value?.resetFields()
}
</script>
