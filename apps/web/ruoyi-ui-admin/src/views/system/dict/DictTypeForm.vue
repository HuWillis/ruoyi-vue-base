<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="80px"
    >
      <el-form-item label="字典名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入字典名称" />
      </el-form-item>
      <el-form-item label="字典类型" prop="type">
        <el-input
          v-model="formData.type"
          :disabled="typeof formData.id !== 'undefined'"
          placeholder="例如 delivery_area"
          maxlength="100"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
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
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" placeholder="请输入内容" type="textarea" />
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
import * as DictTypeApi from '@/api/system/dict/dict.type'
import { useDictEditor } from './useDictEditor'
import { CommonStatusEnum } from '@/utils/constants'

defineOptions({ name: 'SystemDictTypeForm' })

/** 由列表传入，打开和提交表单时不能重新读取其他标签页的租户。 */
const props = defineProps<{ tenantScope: string }>()

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

/**
 * 对话框标题。
 *
 * @since 1.0.0
 */
const dialogTitle = ref('')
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
const formData = ref<DictTypeApi.DictTypeVO>({
  id: undefined,
  name: '',
  type: '',
  status: CommonStatusEnum.ENABLE,
  remark: ''
})
const { dialogVisible, formLoading, openEditor, submitEditor } = useDictEditor(
  formData,
  props.tenantScope
)
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = computed(() => ({
  name: [{ required: true, message: '字典名称不能为空', trigger: 'blur' }],
  type: [
    { required: true, message: '字典类型不能为空', trigger: 'blur' },
    {
      pattern: formType.value === 'create' ? /^[a-z][a-z0-9_]{0,99}$/ : undefined,
      message: '以小写字母开头，仅支持小写字母、数字和下划线',
      trigger: 'blur'
    }
  ],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
}))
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
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  await openEditor(id, (key) => DictTypeApi.getDictType(key, props.tenantScope))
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
  if (!formRef.value) return
  await submitEditor(
    () => formRef.value.validate(),
    async (data) => {
      if (formType.value === 'create') {
        await DictTypeApi.createDictType(data, props.tenantScope)
        message.success(t('common.createSuccess'))
      } else {
        await DictTypeApi.updateDictType(data, props.tenantScope)
        message.success(t('common.updateSuccess'))
      }
      emit('success')
    }
  )
}

/**
 * 恢复表单初始值并清除校验提示。
 *
 * @since 1.0.0
 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    type: '',
    name: '',
    status: CommonStatusEnum.ENABLE,
    remark: ''
  }
  formRef.value?.resetFields()
}
</script>
