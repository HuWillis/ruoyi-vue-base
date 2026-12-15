<template>
  <!-- 第一步，通过流程定义的列表，选择对应的流程 -->
  <template v-if="!selectProcessDefinition">
    <el-input
      v-model="searchName"
      class="w-full sm:!w-50% mb-15px"
      placeholder="请输入流程名称"
      clearable
      @input="handleQuery"
      @clear="handleQuery"
    >
      <template #prefix>
        <Icon icon="ep:search" />
      </template>
    </el-input>
    <ContentWrap v-loading="loading">
      <el-row v-if="filteredProcessDefinitionList?.length">
        <el-col :span="5" :xs="24">
          <div class="category-menu">
            <div
              v-for="category in availableCategories"
              :key="category.code"
              class="flex items-center p-10px cursor-pointer text-14px rounded-md"
              :class="categoryActive.code === category.code ? 'text-#3e7bff bg-#e8eeff' : ''"
              @click="handleCategoryClick(category)"
            >
              {{ category.name }}
            </div>
          </div>
        </el-col>
        <el-col :span="19" :xs="24">
          <el-scrollbar
            ref="scrollWrapper"
            max-height="max(280px, 100dvh - 250px)"
            @scroll="handleScroll"
          >
            <div
              class="mb-20px md:pl-20px"
              v-for="(definitions, categoryCode) in processDefinitionGroup"
              :key="categoryCode"
              :ref="`category-${categoryCode}`"
            >
              <h3 class="text-18px font-bold mb-10px mt-5px">
                {{ getCategoryName(categoryCode as any) }}
              </h3>
              <div class="definition-grid">
                <el-tooltip
                  v-for="definition in definitions"
                  :key="definition.id"
                  :content="definition.description"
                  :disabled="!definition.description || definition.description.trim().length === 0"
                  placement="top"
                >
                  <el-card
                    shadow="hover"
                    class="cursor-pointer definition-item-card"
                    role="button"
                    tabindex="0"
                    @keydown.enter.prevent="handleSelect(definition)"
                    @keydown.space.prevent="handleSelect(definition)"
                    @click="handleSelect(definition)"
                  >
                    <template #default>
                      <div class="flex items-center">
                        <el-image
                          v-if="definition.icon"
                          :src="definition.icon"
                          class="w-32px h-32px shrink-0"
                        />
                        <div v-else class="flow-icon">
                          <span style="font-size: 12px; color: #fff">
                            {{ subString(definition.name, 0, 2) }}
                          </span>
                        </div>
                        <el-text class="!ml-10px break-all" size="large">{{
                          definition.name
                        }}</el-text>
                      </div>
                    </template>
                  </el-card>
                </el-tooltip>
              </div>
            </div>
          </el-scrollbar>
        </el-col>
      </el-row>
      <el-empty class="!py-200px" :image-size="200" description="没有找到搜索结果" v-else />
    </ContentWrap>
  </template>

  <!-- 第二步，填写表单，进行流程的提交 -->
  <ProcessDefinitionDetail
    v-else
    ref="processDefinitionDetailRef"
    :selectProcessDefinition="selectProcessDefinition"
    @cancel="selectProcessDefinition = undefined"
  />
</template>

<script lang="ts" setup>
import * as DefinitionApi from '@/api/bpm/definition'
import * as ProcessInstanceApi from '@/api/bpm/processInstance'
import { CategoryApi, CategoryVO } from '@/api/bpm/category'
import ProcessDefinitionDetail from './ProcessDefinitionDetail.vue'
import { groupBy } from 'lodash-es'
import { subString } from '@/utils/index'

defineOptions({ name: 'BpmProcessInstanceCreate' })

const { proxy } = getCurrentInstance() as any
const route = useRoute() // 路由
const message = useMessage() // 消息

/**
 * 当前搜索关键字。
 *
 * @since 1.0.0
 */
const searchName = ref('')
const processInstanceId: any = route.query.processInstanceId // 流程实例编号。场景：重新发起时
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(true)
/**
 * 分类的列表。
 *
 * @since 1.0.0
 */
const categoryList: any = ref([])
/**
 * 选中的分类。
 *
 * @since 1.0.0
 */
const categoryActive: any = ref({})
/**
 * 流程定义的列表。
 *
 * @since 1.0.0
 */
const processDefinitionList = ref([])

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    // 所有流程分类数据
    await getCategoryList()
    // 所有流程定义数据
    await getProcessDefinitionList()

    // 如果 processInstanceId 非空，说明是重新发起
    if (processInstanceId?.length > 0) {
      const processInstance = await ProcessInstanceApi.getProcessInstance(processInstanceId)
      if (!processInstance) {
        message.error('重新发起流程失败，原因：流程实例不存在')
        return
      }
      const processDefinition = processDefinitionList.value.find(
        (item: any) => item.key == processInstance.processDefinition?.key
      )
      if (!processDefinition) {
        message.error('重新发起流程失败，原因：流程定义不存在')
        return
      }
      await handleSelect(processDefinition, processInstance.formVariables)
    }
  } finally {
    loading.value = false
  }
}

/**
 * 获取所有流程分类数据。
 *
 * @since 1.0.0
 */
const getCategoryList = async () => {
  try {
    // 流程分类
    categoryList.value = await CategoryApi.getCategorySimpleList()
  } finally {
  }
}

/**
 * 获取所有流程定义数据。
 *
 * @since 1.0.0
 */
const getProcessDefinitionList = async () => {
  try {
    // 流程定义
    processDefinitionList.value = await DefinitionApi.getProcessDefinitionList({
      suspensionState: 1
    })
    // 初始化过滤列表为全部流程定义
    filteredProcessDefinitionList.value = processDefinitionList.value

    // 在获取完所有数据后，设置第一个有效分类为激活状态
    if (availableCategories.value.length > 0 && !categoryActive.value?.code) {
      categoryActive.value = availableCategories.value[0]
    }
  } finally {
  }
}

/**
 * 搜索流程。
 *
 * @since 1.0.0
 */
const filteredProcessDefinitionList = ref([]) // 用于存储搜索过滤后的流程定义
/**
 * 按当前筛选条件重新查询列表。
 *
 * @since 1.0.0
 */
const handleQuery = () => {
  if (searchName.value.trim()) {
    // 如果有搜索关键字，进行过滤
    filteredProcessDefinitionList.value = processDefinitionList.value.filter((definition: any) =>
      definition.name.toLowerCase().includes(searchName.value.trim().toLowerCase())
    )
  } else {
    // 如果没有搜索关键字，恢复所有数据
    filteredProcessDefinitionList.value = processDefinitionList.value
  }
  categoryActive.value = availableCategories.value[0] ?? {}
  proxy.$refs.scrollWrapper?.setScrollTop(0)
}

/**
 * 流程定义的分组。
 *
 * @since 1.0.0
 */
const processDefinitionGroup: any = computed(() => {
  if (!processDefinitionList.value?.length) {
    return {}
  }

  // 未配置分类的流程同样允许从列表发起。
  const codes = new Set(categoryList.value.map((category: CategoryVO) => category.code))
  const grouped = groupBy(filteredProcessDefinitionList.value, (item: any) =>
    codes.has(item.category) ? item.category : ''
  )
  // 按照 categoryList 的顺序重新组织数据
  const orderedGroup = Object.create(null)
  categoryList.value.forEach((category: any) => {
    if (grouped[category.code]) {
      orderedGroup[category.code] = grouped[category.code]
    }
  })
  if (grouped['']) orderedGroup[''] = grouped['']
  return orderedGroup
})

/**
 * 左侧分类切换。
 *
 * @param category - 分类
 * @since 1.0.0
 */
const handleCategoryClick = (category: any) => {
  categoryActive.value = category
  const categoryRef = proxy.$refs[`category-${category.code}`] // 获取点击分类对应的 DOM 元素
  if (categoryRef?.length) {
    const scrollWrapper = proxy.$refs.scrollWrapper // 获取右侧滚动容器
    const categoryOffsetTop = categoryRef[0].offsetTop

    // 滚动到对应位置
    scrollWrapper.scrollTo({ top: categoryOffsetTop, behavior: 'smooth' })
  }
}

/**
 * 通过分类 code 获取对应的名称。
 *
 * @param categoryCode - 分类编码
 * @returns 通过分类 code 获取对应的名称
 * @since 1.0.0
 */
const getCategoryName = (categoryCode: string) => {
  return availableCategories.value.find((ctg: any) => ctg.code === categoryCode)?.name
}

/**
 * ========== 表单相关 ==========。
 *
 * @since 1.0.0
 */
const selectProcessDefinition = ref() // 选择的流程定义
const processDefinitionDetailRef = ref()

/**
 * 处理选择流程的按钮操作 *。
 *
 * @param row - 当前数据行
 * @param formVariables - 提交的表单值
 * @since 1.0.0
 */
const handleSelect = async (row, formVariables?) => {
  // 设置选择的流程
  selectProcessDefinition.value = row
  // 初始化流程定义详情
  await nextTick()
  processDefinitionDetailRef.value?.initProcessInfo(row, formVariables)
}

/**
 * 处理滚动事件，和左侧分类联动。
 *
 * @param e - 触发操作的事件
 * @since 1.0.0
 */
const handleScroll = (e: any) => {
  // 直接使用事件对象获取滚动位置
  const scrollTop = e.scrollTop

  // 获取所有分类区域的位置信息
  const categoryPositions = availableCategories.value
    .map((category: CategoryVO) => {
      const categoryRef = proxy.$refs[`category-${category.code}`]
      if (categoryRef?.[0]) {
        return {
          code: category.code,
          offsetTop: categoryRef[0].offsetTop,
          height: categoryRef[0].offsetHeight
        }
      }
      return null
    })
    .filter(Boolean)

  // 查找当前滚动位置对应的分类
  let currentCategory = categoryPositions[0]
  for (const position of categoryPositions) {
    // 为了更好的用户体验，可以添加一个缓冲区域（比如 50px）
    if (scrollTop >= position.offsetTop - 50) {
      currentCategory = position
    } else {
      break
    }
  }

  // 更新当前 active 的分类
  if (currentCategory && categoryActive.value.code !== currentCategory.code) {
    categoryActive.value = availableCategories.value.find(
      (c: CategoryVO) => c.code === currentCategory.code
    )
  }
}

/**
 * 过滤出有流程的分类列表。目的：只展示有流程的分类。
 *
 * @since 1.0.0
 */
const availableCategories = computed(() => {
  const codes = Object.keys(processDefinitionGroup.value)
  const categories = categoryList.value.filter((category: CategoryVO) =>
    codes.includes(category.code)
  )
  if (codes.includes('')) categories.push({ code: '', name: '未分类' })
  return categories
})

/** 初始化 */
onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.flow-icon {
  display: flex;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  background-color: var(--el-color-primary);
  border-radius: 0.25rem;
  align-items: center;
  justify-content: center;
}

.definition-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(240px, 100%), 1fr));
  gap: 12px;
}

.definition-item-card {
  min-width: 0;
  border-radius: 8px;
  transition:
    border-color 0.2s,
    box-shadow 0.2s;

  &:hover,
  &:focus-visible {
    border-color: var(--el-color-primary);
  }

  :deep(.el-card__body) {
    padding: 14px;
  }
}

.category-menu {
  display: flex;
  height: 100%;
  padding-right: 12px;
  border-right: 1px solid var(--el-border-color-lighter);
  flex-direction: column;
}

@media (width <= 767px) {
  .category-menu {
    padding: 0 0 10px;
    overflow-x: auto;
    white-space: nowrap;
    border: 0;
    flex-direction: row;
  }
}
</style>
