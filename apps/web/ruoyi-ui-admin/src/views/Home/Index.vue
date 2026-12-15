<script setup lang="ts">
import { useUserStore } from '@/store/modules/user'
import { checkPermi } from '@/utils/permission'
import { getUnreadNotifyMessageCount } from '@/api/system/notify/message'
import { getTaskTodoPage, getTaskRevisionPage } from '@/api/bpm/task'

defineOptions({ name: 'Index' })

const userStore = useUserStore()
const router = useRouter()
const paths = new Set(
  router
    .getRoutes()
    .filter((route) => !route.meta.hidden)
    .map((route) => route.path)
)
const links = [
  { title: '发起流程', icon: 'ep:position', path: '/bpm/process-instance/create' },
  { title: '我的流程', icon: 'ep:document', path: '/bpm/process-instance/my' },
  { title: '我的已办', icon: 'ep:finished', path: '/bpm/task/done' },
  { title: '我的抄送', icon: 'ep:message', path: '/bpm/process-instance/copy' },
  { title: '用户管理', icon: 'ep:user', path: '/system/user' },
  { title: '角色管理', icon: 'ep:key', path: '/system/role' },
  { title: '代码生成', icon: 'ep:magic-stick', path: '/infra/codegen' },
  { title: '定时任务', icon: 'ep:timer', path: '/infra/job' }
].filter((link) => paths.has(link.path))
const canReadTasks = paths.has('/bpm/task/todo') && checkPermi(['bpm:task:query'])
const options = { pageNo: 1, pageSize: 1 }
const counters = [
  ...(canReadTasks
    ? [
        {
          title: '待我审批',
          path: '/bpm/task/todo',
          icon: 'ep:stamp',
          load: async () => (await getTaskTodoPage(options)).total
        },
        {
          title: '待我修改',
          path: '/bpm/task/todo?tab=revision',
          icon: 'ep:edit-pen',
          load: async () => (await getTaskRevisionPage(options)).total
        }
      ]
    : []),
  {
    title: '未读消息',
    path: '/user/notify-message',
    icon: 'ep:bell',
    load: getUnreadNotifyMessageCount
  }
]
const counts = ref<Record<string, number | null>>({})
const loading = ref(false)

/**
 * 进入工作台时按权限刷新各项，单个接口失败时保留其它入口。
 *
 * @since 1.0.0
 */
const refresh = async () => {
  if (loading.value) return
  loading.value = true
  try {
    await Promise.all(
      counters.map(async (item) => {
        try {
          counts.value[item.path] = await item.load()
        } catch {
          counts.value[item.path] = null
        }
      })
    )
  } finally {
    loading.value = false
  }
}
onMounted(refresh)
onActivated(refresh)
</script>

<template>
  <div class="workbench">
    <section class="welcome">
      <img src="@/assets/imgs/login-cloud-base.webp" alt="" />
      <div>
        <p>{{ userStore.getUser.nickname }}，欢迎回来</p>
        <h1>我的工作台</h1>
      </div>
    </section>

    <section class="panel">
      <header>
        <h2>待处理</h2>
        <el-button text :loading="loading" @click="refresh">
          <Icon v-if="!loading" icon="ep:refresh" class="mr-1" />刷新
        </el-button>
      </header>
      <div class="counters">
        <RouterLink v-for="item in counters" :key="item.path" :to="item.path">
          <Icon :icon="item.icon" :size="22" />
          <div
            >{{ item.title
            }}<strong v-if="counts[item.path] !== null">{{ counts[item.path] ?? '—' }}</strong>
            <small v-else>加载失败，请刷新</small>
          </div>
          <Icon class="arrow" icon="ep:arrow-right" />
        </RouterLink>
      </div>
    </section>

    <section class="panel">
      <header><h2>常用入口</h2></header>
      <div class="shortcuts">
        <RouterLink v-for="link in links" :key="link.path" :to="link.path">
          <Icon :icon="link.icon" :size="19" />{{ link.title }}
        </RouterLink>
        <RouterLink to="/user/profile"><Icon icon="ep:avatar" :size="19" />个人中心</RouterLink>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.workbench {
  display: grid;
  gap: 18px;
  grid-template-columns: minmax(0, 1fr);
  color: var(--el-text-color-primary);
}

.welcome {
  position: relative;
  isolation: isolate;
  display: flex;
  align-items: center;
  min-height: 166px;
  padding: 20px clamp(22px, 4vw, 54px);
  overflow: hidden;
  color: white;
  background:
    radial-gradient(ellipse at 84% 110%, #2362c0, transparent 62%),
    linear-gradient(108deg, #09244e, #103b79);
  border-radius: 14px;

  img {
    position: absolute;
    top: 50%;
    right: 4%;
    z-index: -1;
    width: min(44%, 296px);
    pointer-events: none;
    transform: translateY(-50%);
  }

  div {
    max-width: 60%;
  }

  h1 {
    margin: 8px 0 0;
    font-size: clamp(24px, 3vw, 32px);
  }

  p {
    margin: 0;
    font-size: 15px;
    color: #cbe2ff;
    overflow-wrap: anywhere;
  }
}

.panel {
  padding: clamp(16px, 2vw, 26px);
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 14px;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;

  h2 {
    margin: 0;
    font-size: 17px;
  }
}

.counters,
.shortcuts {
  display: grid;
  gap: 12px;
}

.counters {
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 184px), 1fr));

  a {
    background: var(--el-fill-color-lighter);
  }

  strong,
  small {
    display: block;
    margin-top: 4px;
  }

  strong {
    font-size: 24px;
    font-variant-numeric: tabular-nums;
  }

  small {
    color: var(--el-color-danger);
  }
}

.shortcuts {
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));

  a {
    border: 1px solid var(--el-border-color-lighter);
  }
}

a {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  font-size: 14px;
  color: inherit;
  text-decoration: none;
  border-radius: 10px;

  :deep(.v-icon) {
    color: var(--el-color-primary);
  }

  .arrow {
    margin-left: auto;
  }

  &:hover,
  &:focus-visible {
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
  }
}

@media (width <= 640px) {
  .workbench {
    gap: 12px;
  }

  .welcome {
    min-height: 130px;

    img {
      right: -2%;
    }
  }

  .shortcuts {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  a {
    padding: 12px 8px;
    gap: 6px;
  }
}
</style>
