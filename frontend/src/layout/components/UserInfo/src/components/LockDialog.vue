<script setup lang="ts">
import { useValidator } from '@/hooks/web/useValidator'
import { useDesign } from '@/hooks/web/useDesign'
import { useLockStore } from '@/store/modules/lock'
import avatarImg from '@/assets/imgs/avatar.gif'
import { useUserStore } from '@/store/modules/user'

const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('lock-dialog')

const { required } = useValidator()

const { t } = useI18n()

const lockStore = useLockStore()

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
    type: Boolean
  }
})

const userStore = useUserStore()
const avatar = computed(() => userStore.user.avatar || avatarImg)
const userName = computed(() => userStore.user.nickname ?? 'Admin')

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue'])

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = computed({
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
   * @since 1.0.0
   */
  set: (val) => {
    emit('update:modelValue', val)
  }
})

const dialogTitle = ref(t('lock.lockScreen'))

/**
 * 当前编辑的表单数据。
 *
 * @since 1.0.0
 */
const formData = ref({
  password: undefined
})
/**
 * 按字段配置的表单校验规则。
 *
 * @since 1.0.0
 */
const formRules = reactive({
  password: [required()]
})

/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()
/**
 * 密码输入框 Ref。
 *
 * @since 1.0.0
 */
const passwordRef = ref()
/**
 * 锁定处理中，避免连续回车重复执行。
 *
 * @since 1.0.0
 */
const locking = ref(false)
/**
 * 处理锁。
 *
 * @since 1.0.0
 */
const handleLock = async () => {
  if (!formRef.value || locking.value) return
  locking.value = true
  // 校验表单，校验失败时安全退出
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    locking.value = false
    return
  }
  // 提交请求
  dialogVisible.value = false
  lockStore.setLockInfo({
    ...formData.value,
    isLock: true
  })
}

/**
 * 回车锁定；输入法组合输入（确认候选词）与按住重复触发时忽略。
 *
 * @param e - 触发操作的事件
 * @since 1.0.0
 */
const handleEnter = (e: KeyboardEvent) => {
  if (e.isComposing || e.keyCode === 229 || e.repeat) return
  handleLock()
}

/**
 * 弹窗打开动画结束后聚焦密码框（首次挂载与重新打开都会触发）
 *
 * @since 1.0.0
 */
const handleOpened = () => {
  locking.value = false
  passwordRef.value?.focus()
}
</script>

<template>
  <Dialog
    v-model="dialogVisible"
    width="500px"
    max-height="170px"
    :class="prefixCls"
    :title="dialogTitle"
    @opened="handleOpened"
  >
    <div class="flex flex-col items-center">
      <img :src="avatar" alt="" class="w-70px h-70px rounded-[50%]" />
      <span class="text-14px my-10px text-[var(--top-header-text-color)]">
        {{ userName }}
      </span>
    </div>
    <!-- 阻止原生 submit 默认动作，避免单输入框回车整页刷新 -->
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px" @submit.prevent>
      <el-form-item :label="t('lock.lockPassword')" prop="password">
        <el-input
          ref="passwordRef"
          type="password"
          v-model="formData.password"
          :placeholder="'请输入' + t('lock.lockPassword')"
          clearable
          show-password
          @keydown.enter="handleEnter"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="handleLock">{{ t('lock.lock') }}</el-button>
    </template>
  </Dialog>
</template>

<style lang="scss" scoped>
:global(.v-lock-dialog) {
  @media (width <= 767px) {
    max-width: calc(100vw - 16px);
  }
}
</style>
