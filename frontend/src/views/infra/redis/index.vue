<script setup lang="ts">
import { getCache } from '@/api/infra/redis'
import type { RedisMonitorInfoVO } from '@/api/infra/redis/types'

defineOptions({ name: 'InfraRedis' })

const cache = shallowRef<RedisMonitorInfoVO>()
const loading = ref(false)
const failed = ref(false)
const updatedAt = ref('')
const info = computed(() => cache.value?.info)
const commands = computed(() =>
  [...(cache.value?.commandStats ?? [])].sort((a, b) => b.calls - a.calls)
)
const maxCalls = computed(() => Math.max(1, commands.value[0]?.calls ?? 0))
const memoryLimit = computed(() => Number(info.value?.maxmemory))
const memoryPercent = computed(() =>
  memoryLimit.value > 0
    ? Math.min(100, (Number(info.value?.used_memory) / memoryLimit.value) * 100)
    : 0
)
const details = computed(() => {
  const data = info.value
  if (!data) return []
  return [
    ['Redis 版本', data.redis_version],
    [
      '运行模式',
      { standalone: '单机', cluster: '集群', sentinel: '哨兵' }[data.redis_mode] ?? data.redis_mode
    ],
    ['端口', data.tcp_port],
    ['运行时间', data.uptime_in_days + ' 天'],
    ['用户态 CPU 时间', Number(data.used_cpu_user).toFixed(2) + ' 秒'],
    ['AOF 持久化', data.aof_enabled === '1' ? '开启' : '关闭'],
    ['上次 RDB 保存', data.rdb_last_bgsave_status === 'ok' ? '成功' : data.rdb_last_bgsave_status],
    [
      '网络入站 / 出站',
      data.instantaneous_input_kbps + ' / ' + data.instantaneous_output_kbps + ' KB/s'
    ]
  ]
})

/**
 * 每次刷新只读取一次，确保指标和命令统计来自同一份快照。
 *
 * @since 1.0.0
 */
const refresh = async () => {
  if (loading.value) return
  loading.value = true
  failed.value = false
  try {
    cache.value = await getCache()
    updatedAt.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
}
onMounted(refresh)
</script>

<template>
  <section class="redis-monitor" v-loading="loading">
    <header>
      <h2>Redis 监控</h2>
      <span v-if="updatedAt">更新于 {{ updatedAt }}</span>
      <el-button :loading="loading" @click="refresh">
        <Icon icon="ep:refresh" class="mr-1" />刷新
      </el-button>
    </header>
    <el-alert
      v-if="failed"
      type="warning"
      :closable="false"
      show-icon
      :title="cache ? '刷新失败，已保留上次数据' : '暂时无法获取监控数据，请刷新重试'"
    />
    <template v-if="cache && info">
      <div class="metrics">
        <el-card
          v-for="[label, value] in [
            ['键总数', cache.dbSize.toLocaleString()],
            ['客户端连接', info.connected_clients],
            ['每秒操作数', info.instantaneous_ops_per_sec],
            ['已用内存', info.used_memory_human]
          ]"
          :key="label"
          shadow="never"
        >
          {{ label }}
          <strong>{{ value }}</strong>
        </el-card>
      </div>
      <div class="charts">
        <el-card header="命令调用次数" shadow="never">
          <el-empty v-if="!commands.length" description="暂无命令记录" />
          <el-scrollbar v-else max-height="365px">
            <div v-for="row in commands" :key="row.command" class="command">
              <span :title="row.command">{{ row.command }}</span>
              <el-progress
                :percentage="(row.calls / maxCalls) * 100"
                :show-text="false"
                :stroke-width="8"
              />
              <b>{{ row.calls.toLocaleString() }}</b>
            </div>
          </el-scrollbar>
        </el-card>
        <div class="side">
          <el-card header="内存使用" shadow="never">
            <div class="memory">
              <b>峰值 {{ info.used_memory_peak_human }}</b>
              <span>上限 {{ memoryLimit > 0 ? info.maxmemory_human : '未限制' }}</span>
            </div>
            <el-progress v-if="memoryLimit > 0" :percentage="Number(memoryPercent.toFixed(1))" />
          </el-card>
          <el-card header="服务信息" shadow="never">
            <div v-for="[label, value] in details" :key="label" class="detail">
              <span>{{ label }}</span
              ><b>{{ value }}</b>
            </div>
          </el-card>
        </div>
      </div>
    </template>
  </section>
</template>

<style scoped lang="scss">
.redis-monitor,
.side,
.metrics,
.charts {
  display: grid;
  min-width: 0;
  gap: 16px;
}

.redis-monitor {
  min-height: 140px;
  color: var(--el-text-color-regular);
  align-content: start;
}

header,
.memory,
.detail {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

header span,
.detail span {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

h2 {
  margin: 0 auto 0 0;
  font-size: 20px;
}

.metrics {
  grid-template-columns: repeat(4, minmax(0, 1fr));

  strong {
    display: block;
    margin-top: 8px;
    font-size: clamp(18px, 2vw, 26px);
    color: var(--el-text-color-primary);
    overflow-wrap: anywhere;
  }
}

.charts {
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 1fr);
}

.command {
  display: grid;
  grid-template-columns: minmax(80px, 30%) 1fr auto;
  gap: 12px;
  align-items: center;
  padding-right: 10px;

  span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.detail,
.command,
.memory {
  min-height: 34px;
  font-size: 14px;
  font-variant-numeric: tabular-nums;
}

b {
  font-weight: 500;
}

@media (width <= 960px) {
  .charts {
    grid-template-columns: minmax(0, 1fr);
  }

  .metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
