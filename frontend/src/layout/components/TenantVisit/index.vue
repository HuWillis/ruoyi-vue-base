<template>
  <div>
    <el-select
      filterable
      placeholder="请选择租户"
      class="tenant-select"
      v-model="value"
      @change="handleChange"
      clearable
    >
      <el-option v-for="item in tenants" :key="item.id" :label="item.name" :value="item.id" />
    </el-select>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useDictStoreWithOut } from '@/store/modules/dict'
import * as TenantApi from '@/api/system/tenant'
import { getVisitTenantId, setVisitTenantId } from '@/utils/auth'
import { useMessage } from '@/hooks/web/useMessage'
import { useTagsView } from '@/hooks/web/useTagsView'

const message = useMessage() // 消息弹窗
const tagsView = useTagsView() // 标签页操作

/**
 * 当前选中的租户 ID。
 *
 * @since 1.0.0
 */
const value = ref(getVisitTenantId())
/**
 * 租户列表。
 *
 * @since 1.0.0
 */
const tenants = ref<any[]>([])

/**
 * 切换代访身份或返回本租户，刷新页面时由路由守卫加载对应字典。
 *
 * @param id - 代访租户编号，清空时返回本租户
 * @since 1.0.0
 */
const handleChange = (id?: EntityId) => {
  setVisitTenantId(id)
  useDictStoreWithOut().clearDict()
  // 关闭其他标签页，只保留当前页
  tagsView.closeOther()
  // 刷新当前页面
  tagsView.refreshPage()
  // 提示切换成功
  const tenant = tenants.value.find((item) => item.id === id)
  if (tenant) {
    message.success(`切换当前租户为: ${tenant.name}`)
  }
}

onMounted(async () => {
  tenants.value = await TenantApi.getTenantList()
})
</script>

<style scoped>
.tenant-select {
  width: 180px;
}

@media (width <= 767px) {
  .tenant-select {
    width: clamp(100px, 36vw, 160px);
  }
}
</style>
