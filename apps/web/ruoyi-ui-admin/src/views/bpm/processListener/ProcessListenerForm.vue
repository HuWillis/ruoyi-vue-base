<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="110px"
      v-loading="formLoading"
    >
      <el-form-item label="名字" prop="name">
        <el-input v-model="formData.name" placeholder="请输入名字" />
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
      <el-form-item label="类型" prop="type">
        <el-select
          v-model="formData.type"
          placeholder="请选择类型"
          @change="formData.event = undefined"
        >
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.BPM_PROCESS_LISTENER_TYPE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="事件" prop="event">
        <el-select v-model="formData.event" placeholder="请选择事件">
          <el-option
            v-for="event in eventOptions"
            :label="event.label"
            :value="event.value"
            :key="event.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="值类型" prop="valueType">
        <el-select v-model="formData.valueType" placeholder="请选择值类型">
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.BPM_PROCESS_LISTENER_VALUE_TYPE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="类路径" prop="value" v-if="formData.valueType === 'class'">
        <el-input v-model="formData.value" placeholder="请输入类路径" />
      </el-form-item>
      <el-form-item label="表达式" prop="value" v-else>
        <el-input v-model="formData.value" placeholder="请输入表达式" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import {
  BPM_PROCESS_LISTENER_EXECUTION_EVENT_OPTIONS,
  BPM_PROCESS_LISTENER_TASK_EVENT_OPTIONS
} from '@/utils/constants'
import { getIntDictOptions, getStrDictOptions, DICT_TYPE } from '@/utils/dict'
import { ProcessListenerApi, ProcessListenerVO } from '@/api/bpm/processListener'
import { CommonStatusEnum } from '@/utils/constants'

/** BPM 流程 表单 */
defineOptions({ name: 'ProcessListenerForm' })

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
  id: undefined as EntityId | undefined,
  name: undefined as string | undefined,
  type: undefined as string | undefined,
  status: undefined as number | undefined,
  event: undefined as string | undefined,
  valueType: undefined as string | undefined,
  value: undefined as string | undefined
})
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = reactive({
  name: [{ required: true, message: '名字不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'blur' }],
  event: [{ required: true, message: '监听事件不能为空', trigger: 'blur' }],
  valueType: [{ required: true, message: '值类型不能为空', trigger: 'change' }],
  value: [{ required: true, message: '值不能为空', trigger: 'blur' }]
})
const eventOptions = computed(() =>
  formData.value.type === 'execution'
    ? BPM_PROCESS_LISTENER_EXECUTION_EVENT_OPTIONS
    : BPM_PROCESS_LISTENER_TASK_EVENT_OPTIONS
)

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
      formData.value = await ProcessListenerApi.getProcessListener(id)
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
    const data = formData.value as unknown as ProcessListenerVO
    if (formType.value === 'create') {
      await ProcessListenerApi.createProcessListener(data)
      message.success(t('common.createSuccess'))
    } else {
      await ProcessListenerApi.updateProcessListener(data)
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
    type: undefined,
    status: CommonStatusEnum.ENABLE,
    event: undefined,
    valueType: undefined,
    value: undefined
  }
  formRef.value?.resetFields()
}
</script>
