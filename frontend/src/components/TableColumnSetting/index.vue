<template>
  <el-button v-bind="$attrs" @click="drawerVisible = true">
    <Icon class="mr-5px" icon="ep:setting" />
    {{ buttonText }}
  </el-button>
  <el-drawer v-model="drawerVisible" :size="drawerSize" :title="buttonText" append-to-body>
    <el-checkbox-group
      v-model="checkedColumns"
      class="flex flex-col border-t border-[var(--el-border-color-lighter)]"
      @change="save"
    >
      <div
        v-for="column in columns"
        :key="column.prop"
        class="h-48px flex items-center border-b border-[var(--el-border-color-lighter)] px-4px"
      >
        <el-checkbox :value="column.prop" class="!mr-0 !h-full !w-full">
          {{ column.label }}
        </el-checkbox>
      </div>
    </el-checkbox-group>
    <template #footer>
      <div class="flex justify-between">
        <el-button @click="reset">
          <Icon class="mr-5px" icon="ep:refresh-left" />
          恢复默认
        </el-button>
        <el-button type="primary" @click="drawerVisible = false">确定</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { useCache } from '@/hooks/web/useCache'

defineOptions({ name: 'TableColumnSetting', inheritAttrs: false })

/**
 * 表格列的展示和取值规则。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface TableColumn {
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 属性名。
   *
   * @since 1.0.0
   */
  prop: string
  /**
   * 是否可见。
   *
   * @since 1.0.0
   */
  visible?: boolean
}

const props = withDefaults(
  defineProps<{
    /**
     * 表格列配置。
     *
     * @since 1.0.0
     */
    columns: TableColumn[]
    /**
     * 按钮文字。
     *
     * @since 1.0.0
     */
    buttonText?: string
    /**
     * 抽屉展开尺寸。
     *
     * @since 1.0.0
     */
    drawerSize?: string | number
    /**
     * 列展示的本地存储 Key；不传时只在当前页面内生效。
     *
     * @since 1.0.0
     */
    storageKey?: string
  }>(),
  {
    buttonText: '列展示',
    drawerSize: 400
  }
)

// 列展示本地存储 Key 的前缀；存储在读写时才创建，浏览器禁止访问存储时只影响持久化，不影响组件本身
const STORAGE_KEY_PREFIX = 'tableColumnSetting:'

const checkedColumns = ref<string[]>([])
const drawerVisible = ref(false)

/**
 * 获得已保存的列展示，按列 prop 记录是否展示；存储不可用或内容无效时返回 undefined。
 *
 * @returns 已保存的列展示，按列 prop 记录是否展示；存储不可用或内容无效时返回 undefined
 * @since 1.0.0
 */
const getSavedColumns = (): Record<string, boolean> | undefined => {
  if (!props.storageKey) {
    return undefined
  }
  try {
    const saved = useCache().wsCache.get(STORAGE_KEY_PREFIX + props.storageKey)
    return saved && typeof saved === 'object' && !Array.isArray(saved) ? saved : undefined
  } catch {
    return undefined
  }
}

/**
 * 加载列展示：已保存的列按保存的设置，新增的列按自身默认。
 *
 * @since 1.0.0
 */
const load = () => {
  const savedColumns = getSavedColumns()
  checkedColumns.value = props.columns
    .filter((column) => {
      const saved = savedColumns?.[column.prop]
      return typeof saved === 'boolean' ? saved : column.visible !== false
    })
    .map((column) => column.prop)
}

/**
 * 保存列展示：只保存当前列，已不存在的列不再保留。
 *
 * @since 1.0.0
 */
const save = () => {
  if (!props.storageKey) {
    return
  }
  const columns = Object.fromEntries(
    props.columns.map((column) => [column.prop, checkedColumns.value.includes(column.prop)])
  )
  try {
    useCache().wsCache.set(STORAGE_KEY_PREFIX + props.storageKey, columns)
  } catch {
    // 存储不可用时，列展示只在当前页面内生效
  }
}

/**
 * 重置列展示，并清除已保存的设置。
 *
 * @since 1.0.0
 */
const reset = () => {
  checkedColumns.value = props.columns
    .filter((column) => column.visible !== false)
    .map((column) => column.prop)
  if (!props.storageKey) {
    return
  }
  try {
    useCache().wsCache.delete(STORAGE_KEY_PREFIX + props.storageKey)
  } catch {
    // 存储不可用时无需清除
  }
}

/**
 * 判断列是否展示。
 *
 * @param prop - 属性名
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isVisible = (prop: string) => checkedColumns.value.includes(prop)

// 只在列集合或存储 Key 变化时重新加载，列名随模型等变化时保留已调整的列展示；加载只读取，不写入存储
watch([() => props.storageKey, () => props.columns.map((column) => column.prop).join(',')], load, {
  immediate: true
})

defineExpose({ isVisible, reset })
</script>
