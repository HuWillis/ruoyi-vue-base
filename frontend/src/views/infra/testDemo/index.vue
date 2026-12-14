<script setup lang="ts">
import { checkPermi } from '@/utils/permission'

defineOptions({ name: 'InfraTestDemo' })
const router = useRouter()
const active = ref('table')
const examples = [
  {
    key: 'table',
    label: 'MySQL 表',
    code: `CREATE TABLE sales_order (
  order_id BIGINT NOT NULL COMMENT '订单编号',
  tenant_id BIGINT NOT NULL COMMENT '租户编号',
  order_no VARCHAR(64) NOT NULL COMMENT '订单号',
  amount DECIMAL(12, 2) NOT NULL COMMENT '金额（元）',
  creator VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_tenant_order_no (tenant_id, order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单';`
  },
  {
    key: 'entity',
    label: 'Java 实体',
    code: `@TableName("sales_order")
public class OrderDO extends TenantBaseDO {
    @TableId(value = "order_id", type = IdType.ASSIGN_ID)
    private Long orderId;
    private String orderNo;
    private BigDecimal amount;
}`
  },
  {
    key: 'api',
    label: '前端接口',
    code: `// 接口沿用 id，长整型编号按字符串传递
interface OrderVO {
  id: EntityId
  orderNo: string
  amount: number
}`
  }
]
</script>

<template>
  <ContentWrap title="代码生成案例">
    <p class="description"
      >以销售订单为例，查看业务主键、雪花 ID
      和金额字段在各层的写法。示例仅供阅读，不会创建表或写入数据。</p
    >
    <el-tabs v-model="active">
      <el-tab-pane
        v-for="example in examples"
        :key="example.key"
        :name="example.key"
        :label="example.label"
      >
        <pre tabindex="0"><code>{{ example.code }}</code></pre>
      </el-tab-pane>
    </el-tabs>
    <div class="next-step">
      <span>在代码生成中导入已有表，设置上级菜单，即可预览或下载完整代码。</span>
      <el-button
        v-if="
          checkPermi(['infra:codegen:query']) &&
          router.getRoutes().some((r) => r.path === '/infra/codegen')
        "
        type="primary"
        @click="router.push('/infra/codegen')"
        >前往代码生成</el-button
      >
    </div>
  </ContentWrap>
</template>

<style scoped>
.description,
.next-step {
  font-size: 14px;
  line-height: 1.7;
  color: var(--el-text-color-regular);
}

.next-step {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px;
}

pre {
  padding: 18px;
  margin: 0 0 12px;
  overflow-x: auto;
  font-size: 13px;
  line-height: 1.8;
  color: var(--el-text-color-primary);
  background: var(--el-fill-color-light);
  border-radius: 8px;
}
</style>
