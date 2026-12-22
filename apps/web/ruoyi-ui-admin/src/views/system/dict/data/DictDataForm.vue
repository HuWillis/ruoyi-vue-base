<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="80px"
    >
      <el-form-item label="字典类型" prop="dictType">
        <el-input v-model="formData.dictType" disabled placeholder="请输入参数名称" />
      </el-form-item>
      <el-form-item label="数据标签" prop="label">
        <el-input v-model="formData.label" placeholder="请输入数据标签" />
      </el-form-item>
      <el-form-item label="数据键值" prop="value">
        <el-input
          v-model="formData.value"
          :disabled="formType !== 'create'"
          placeholder="请输入数据键值"
        />
      </el-form-item>
      <el-form-item label="显示排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" controls-position="right" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status" :disabled="formType === 'display'">
          <el-radio
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :value="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="颜色类型" prop="colorType">
        <el-select v-model="formData.colorType">
          <el-option
            v-for="item in colorTypeOptions"
            :key="item.value"
            :label="item.label + '(' + item.value + ')'"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="CSS Class" prop="cssClass">
        <el-input v-model="formData.cssClass" placeholder="请输入 CSS Class" />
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
import type { FormRules } from 'element-plus'
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import * as DictDataApi from '@/api/system/dict/dict.data'
import { useDictEditor } from '../useDictEditor'
import { CommonStatusEnum } from '@/utils/constants'

defineOptions({ name: 'SystemDictDataForm' })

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
const formData = ref<DictDataApi.DictDataVO>({
  id: undefined,
  sort: undefined,
  label: '',
  value: '',
  dictType: '',
  status: CommonStatusEnum.ENABLE,
  colorType: '',
  cssClass: '',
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
const formRules = reactive<FormRules>({
  label: [{ required: true, whitespace: true, message: '数据标签不能为空', trigger: 'blur' }],
  value: [
    { required: true, message: '数据键值不能为空', trigger: 'blur' },
    {
      validator: (_rule, value: string, callback) => {
        if (formType.value === 'create' && value !== value?.trim()) {
          callback(new Error('字典键值不能包含首尾空白'))
        } else if (formType.value === 'create' && value?.includes(',')) {
          callback(new Error('字典键值不能包含英文逗号，请使用独立编码'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  sort: [{ required: true, message: '数据顺序不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()

// 数据标签回显样式
const colorTypeOptions = readonly([
  {
    value: 'default',
    label: '默认'
  },
  {
    value: 'primary',
    label: '主要'
  },
  {
    value: 'success',
    label: '成功'
  },
  {
    value: 'info',
    label: '信息'
  },
  {
    value: 'warning',
    label: '警告'
  },
  {
    value: 'danger',
    label: '危险'
  }
])

/**
 * 打开当前面板并准备展示数据。
 *
 * @param type - 类型标识
 * @param row - 编辑行，标准项可能没有数据库主键
 * @param dictType - 字典类型
 * @since 1.0.0
 */
const open = async (type: string, row?: DictDataApi.DictDataVO, dictType?: string) => {
  dialogTitle.value = type === 'display' ? '修改展示' : t('action.' + type)
  formType.value = type
  resetForm()
  if (dictType) {
    formData.value.dictType = dictType
  }
  if (type === 'display' && row) {
    formData.value = { ...row }
  }
  await openEditor(
    row?.id,
    type === 'update' ? (id) => DictDataApi.getDictData(id, props.tenantScope) : undefined
  )
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success', 'reload'])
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
        await DictDataApi.createDictData(data, props.tenantScope)
        message.success(t('common.createSuccess'))
      } else {
        if (formType.value === 'display') {
          try {
            await DictDataApi.saveDisplay(data, props.tenantScope)
          } catch (error) {
            // 保留本次草稿和原版本。重新打开时从列表获取新版本，禁止自动重放旧草稿。
            if (dialogVisible.value && data === formData.value) emit('reload')
            throw error
          }
        } else {
          await DictDataApi.updateDictData(data, props.tenantScope)
        }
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
    sort: undefined,
    label: '',
    value: '',
    dictType: '',
    status: CommonStatusEnum.ENABLE,
    colorType: '',
    cssClass: '',
    remark: ''
  }
  formRef.value?.resetFields()
}
</script>
