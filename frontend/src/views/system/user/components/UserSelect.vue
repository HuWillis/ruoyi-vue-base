<!-- 系统用户选择器：纯下拉，前端过滤（支持 nickname），展示部门 -->
<template>
  <el-select
    v-model="selectValue"
    :placeholder="placeholder"
    :disabled="disabled"
    :clearable="clearable"
    filterable
    :filter-method="handleFilter"
    class="!w-1/1"
    @change="handleChange"
  >
    <el-option v-for="item in filteredList" :key="item.id" :label="item.nickname" :value="item.id">
      <div class="flex items-center gap-8px">
        <span>{{ item.nickname }}</span>
        <el-tag v-if="item.deptName" size="small" type="info" class="ml-4px">
          {{ item.deptName }}
        </el-tag>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import * as UserApi from '@/api/system/user'

defineOptions({ name: 'UserSelect' })

const props = withDefaults(
  defineProps<{
    /**
     * 双向绑定的当前值。
     *
     * @since 1.0.0
     */
    modelValue?: number
    /**
     * 是否禁用交互。
     *
     * @since 1.0.0
     */
    disabled?: boolean
    /**
     * 是否允许清空已选值。
     *
     * @since 1.0.0
     */
    clearable?: boolean
    /**
     * 未填写时的输入提示。
     *
     * @since 1.0.0
     */
    placeholder?: string
  }>(),
  {
    disabled: false,
    clearable: true,
    placeholder: '请选择用户'
  }
)

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  /**
   * 更新 modelValue 绑定值时传递的新值。
   *
   * @since 1.0.0
   */
  'update:modelValue': [value: number | undefined]
  /**
   * 值发生变化时触发的事件。
   *
   * @since 1.0.0
   */
  change: [item: UserApi.UserVO | undefined]
}>()

const allList = ref<UserApi.UserVO[]>([])
const filteredList = ref<UserApi.UserVO[]>([])

const selectValue = computed({
  /**
   * 读取当前值。
   *
   * @returns 当前值
   * @since 1.0.0
   */
  get: () => props.modelValue,
  /**
   * 写入新的绑定值。
   *
   * @param val - 输入值
   * @returns 写入新的绑定值的结果
   * @since 1.0.0
   */
  set: (val) => emit('update:modelValue', val)
})

/**
 * 前端过滤（nickname + deptName）
 *
 * @param query - 查询参数
 * @since 1.0.0
 */
const handleFilter = (query: string) => {
  if (!query) {
    filteredList.value = allList.value
    return
  }
  const keyword = query.toLowerCase()
  filteredList.value = allList.value.filter(
    (item) =>
      item.nickname?.toLowerCase().includes(keyword) ||
      (item as any).deptName?.toLowerCase().includes(keyword)
  )
}

/**
 * 同步用户修改后的值。
 *
 * @param val - 输入值
 * @since 1.0.0
 */
const handleChange = (val: number | undefined) => {
  const item = allList.value.find((o) => o.id === val)
  emit('change', item)
}

/** 加载用户列表 */
onMounted(async () => {
  allList.value = await UserApi.getSimpleUserList()
  filteredList.value = allList.value
})
</script>
