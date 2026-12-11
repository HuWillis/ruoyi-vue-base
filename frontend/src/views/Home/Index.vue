<script setup lang="ts">
import { useUserStore } from '@/store/modules/user'

defineOptions({ name: 'Index' })
const userStore = useUserStore()
</script>

<template>
  <ContentWrap>
    <h1 class="text-2xl font-semibold">RuoYi Vue Base</h1>
    <p class="mt-3 text-[var(--el-text-color-regular)]">
      欢迎，{{ userStore.getUser.nickname }}。从左侧菜单进入系统管理、基础设施或工作流。
    </p>
    <el-divider />
    <el-descriptions title="平台能力" :column="1" border>
      <el-descriptions-item label="系统管理">
        用户、角色、部门、菜单权限、数据权限、多租户与消息通知
      </el-descriptions-item>
      <el-descriptions-item label="基础设施">
        代码生成、文件存储、定时任务、配置管理与运行日志
      </el-descriptions-item>
      <el-descriptions-item label="工作流">
        流程与表单设计、审批任务、流程实例和抄送
      </el-descriptions-item>
    </el-descriptions>
  </ContentWrap>
</template>
