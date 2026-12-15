<!-- 基于 ruoyi-vue3 的 Pagination 重构，核心是简化无用的属性，并使用 ts 重写 -->
<template>
  <el-pagination
    v-show="total > 0"
    v-model:current-page="currentPage"
    v-model:page-size="pageSize"
    :background="true"
    :page-sizes="[10, 20, 30, 50, 100]"
    :pager-count="compact ? 5 : pagerCount"
    :total="total"
    :size="compact || isSmall ? 'small' : 'default'"
    class="list-pagination"
    :layout="
      compact ? 'total, sizes, prev, pager, next' : 'total, sizes, prev, pager, next, jumper'
    "
    @size-change="handleSizeChange"
    @current-change="handleCurrentChange"
  />
</template>
<script lang="ts" setup>
import { useMediaQuery } from '@vueuse/core'
import { useAppStore } from '@/store/modules/app'

defineOptions({ name: 'Pagination' })

// 此处解决了当全局size为small的时候分页组件样式太大的问题
const appStore = useAppStore()
const compact = useMediaQuery('(max-width: 1100px)')
const isSmall = computed(() => appStore.currentSize === 'small')

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 总条目数。
   *
   * @since 1.0.0
   */
  total: {
    required: true,
    type: Number
  },
  /**
   * 当前页数：pageNo。
   *
   * @since 1.0.0
   */
  page: {
    type: Number,
    default: 1
  },
  /**
   * 每页显示条目个数：pageSize。
   *
   * @since 1.0.0
   */
  limit: {
    type: Number,
    default: 20
  },
  // 设置最大页码按钮数。 页码按钮的数量，当总页数超过该值时会折叠
  /**
   * 移动端页码按钮的数量端默认值 5。
   *
   * @since 1.0.0
   */
  pagerCount: {
    type: Number,
    default: 7
  }
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:page', 'update:limit', 'pagination'])
const currentPage = computed({
  /**
   * 读取当前值。
   *
   * @returns 当前值
   * @since 1.0.0
   */
  get() {
    return props.page
  },
  /**
   * 写入新的绑定值。
   *
   * @param val - 输入值
   * @since 1.0.0
   */
  set(val) {
    // 触发 update:page 事件，更新 limit 属性，从而更新 pageNo
    emit('update:page', val)
  }
})
const pageSize = computed({
  /**
   * 读取当前值。
   *
   * @returns 当前值
   * @since 1.0.0
   */
  get() {
    return props.limit
  },
  /**
   * 写入新的绑定值。
   *
   * @param val - 输入值
   * @since 1.0.0
   */
  set(val) {
    // 触发 update:limit 事件，更新 limit 属性，从而更新 pageSize
    emit('update:limit', val)
  }
})
/**
 * 处理大小变更。
 *
 * @param val - 输入值
 * @since 1.0.0
 */
const handleSizeChange = (val) => {
  // 如果修改后超过最大页面，强制跳转到第 1 页
  if (currentPage.value * val > props.total) {
    currentPage.value = 1
  }
  // 触发 pagination 事件，重新加载列表
  emit('pagination', { page: currentPage.value, limit: val })
}
/**
 * 处理当前变更。
 *
 * @param val - 输入值
 * @since 1.0.0
 */
const handleCurrentChange = (val) => {
  // 触发 pagination 事件，重新加载列表
  emit('pagination', { page: val, limit: pageSize.value })
}
</script>

<style scoped lang="scss">
.list-pagination {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px 0;
  margin: 15px 0 5px;

  @media (width <= 640px) {
    justify-content: center;

    :deep(.el-pagination__sizes) {
      margin-right: 0;
    }

    &::after {
      order: 1;
      flex-basis: 100%;
      content: '';
    }

    :deep(.btn-prev),
    :deep(.el-pager),
    :deep(.btn-next) {
      order: 2;
    }
  }
}
</style>
