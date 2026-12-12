<template>
  <el-form ref="listenerFormRef" :model="configForm" label-position="top">
    <div v-for="(listener, listenerIdx) in taskListener" :key="listenerIdx">
      <el-divider content-position="left">
        <el-text tag="b" size="large">{{ listener.name }}</el-text>
      </el-divider>
      <el-form-item>
        <el-switch
          v-model="configForm[`task${listener.type}ListenerEnable`]"
          active-text="开启"
          inactive-text="关闭"
        />
      </el-form-item>
      <div v-if="configForm[`task${listener.type}ListenerEnable`]">
        <el-form-item>
          <el-alert
            title="仅支持 POST 请求，以请求体方式接收参数"
            type="warning"
            show-icon
            :closable="false"
          />
        </el-form-item>
        <el-form-item
          label="请求地址"
          :prop="`task${listener.type}ListenerPath`"
          :rules="{
            required: true,
            message: '请求地址不能为空',
            trigger: 'blur'
          }"
        >
          <el-input v-model="configForm[`task${listener.type}ListenerPath`]" />
        </el-form-item>
        <HttpRequestParamSetting
          :header="configForm[`task${listener.type}Listener`].header"
          :body="configForm[`task${listener.type}Listener`].body"
          :bind="`task${listener.type}Listener`"
        />
      </div>
    </div>
  </el-form>
</template>

<script setup lang="ts">
import HttpRequestParamSetting from './HttpRequestParamSetting.vue'

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue: {
    type: Object,
    required: true
  },
  /**
   * 表单字段选项。
   *
   * @since 1.0.0
   */
  formFieldOptions: {
    type: Object,
    required: true
  }
})
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue'])
const listenerFormRef = ref()
const configForm = computed({
  /**
   * 读取当前值。
   *
   * @returns 当前值
   * @since 1.0.0
   */
  get() {
    return props.modelValue
  },
  /**
   * 写入新的绑定值。
   *
   * @param newValue - 新值
   * @since 1.0.0
   */
  set(newValue) {
    emit('update:modelValue', newValue)
  }
})
const taskListener = ref([
  {
    name: '创建任务',
    type: 'Create'
  },
  {
    name: '指派任务执行人员',
    type: 'Assign'
  },
  {
    name: '完成任务',
    type: 'Complete'
  }
])

/**
 * 根据当前规则校验输入。
 *
 * @returns 异步操作完成后的结果
 * @since 1.0.0
 */
const validate = async () => {
  if (!listenerFormRef) return false
  return await listenerFormRef.value.validate()
}

defineExpose({ validate })
</script>
