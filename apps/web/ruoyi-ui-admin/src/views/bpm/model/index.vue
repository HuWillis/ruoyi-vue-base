<template>
  <ContentWrap>
    <div class="model-heading flex flex-wrap justify-between items-center">
      <h3 class="font-extrabold">流程模型</h3>
      <!-- 搜索工作栏 -->
      <el-form
        v-if="!isCategorySorting"
        class="model-toolbar flex flex-wrap"
        :model="queryParams"
        ref="queryFormRef"
        :inline="true"
        label-width="68px"
        @submit.prevent
      >
        <el-form-item prop="name" class="model-search">
          <el-input
            v-model="queryParams.name"
            placeholder="搜索流程"
            clearable
            @keyup.enter="handleQuery"
            @clear="handleQuery"
            class="!w-240px"
          >
            <template #append>
              <el-button aria-label="搜索流程" @click="handleQuery"
                ><Icon icon="ep:search"
              /></el-button>
            </template>
          </el-input>
        </el-form-item>
        <!-- 右上角：新建模型、更多操作 -->
        <el-form-item>
          <el-button type="primary" @click="openForm('create')" v-hasPermi="['bpm:model:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新建模型
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button @click="modelImportFormRef?.open()" v-hasPermi="['bpm:model:import']">
            <Icon icon="ep:upload" class="mr-5px" /> 导入模型
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-dropdown
            v-if="checkPermi(['bpm:category:create', 'bpm:category:update'])"
            @command="(command) => handleCommand(command)"
            placement="bottom-end"
          >
            <el-button class="w-30px" aria-label="模型与分类设置" plain>
              <Icon icon="ep:setting" />
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-if="checkPermi(['bpm:category:create'])"
                  command="handleCategoryAdd"
                >
                  <Icon icon="ep:circle-plus" :size="13" class="mr-5px" />
                  新建分类
                </el-dropdown-item>
                <el-dropdown-item
                  v-if="checkPermi(['bpm:category:update'])"
                  :disabled="sortableIds.length < 2"
                  command="handleCategorySort"
                >
                  <Icon icon="fa:sort-amount-desc" :size="13" class="mr-5px" />
                  分类排序
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-form-item>
      </el-form>
      <div class="mr-20px" v-else>
        <el-button @click="handleCategorySortCancel"> 取 消 </el-button>
        <el-button type="primary" @click="handleCategorySortSubmit"> 保存排序 </el-button>
      </div>
    </div>

    <el-divider />

    <!-- 按照分类，展示其所属的模型列表 -->
    <div v-loading="loading" class="min-h-100px sm:px-15px">
      <el-empty
        v-if="!loading && !categoryGroup.length"
        :description="queryParams.name ? '没有匹配的流程' : '暂无流程分类'"
      >
        <el-button
          v-if="!queryParams.name && checkPermi(['bpm:category:create'])"
          type="primary"
          plain
          @click="handleCategoryAdd"
          >新建分类</el-button
        >
      </el-empty>
      <draggable
        :disabled="!isCategorySorting"
        v-model="categoryGroup"
        item-key="id"
        :animation="400"
      >
        <template #item="{ element }">
          <ContentWrap
            class="rounded-lg transition-all duration-300 ease-in-out hover:shadow-xl"
            :body-style="{ padding: 0 }"
            :key="element.id"
          >
            <CategoryDraggableModel
              :isCategorySorting="isCategorySorting"
              :categoryInfo="element"
              @success="getList"
            />
          </ContentWrap>
        </template>
      </draggable>
    </div>
  </ContentWrap>

  <!-- 表单弹窗：添加分类 -->
  <CategoryForm ref="categoryFormRef" @success="getList" />
  <ModelImportForm ref="modelImportFormRef" @success="getList" />
  <!-- 弹窗：表单详情 -->
  <Dialog title="表单详情" v-model="formDetailVisible" width="800">
    <form-create :rule="formDetailPreview.rule" :option="formDetailPreview.option" />
  </Dialog>
</template>

<script lang="ts" setup>
import { checkPermi } from '@/utils/permission'
import draggable from 'vuedraggable'
import { CategoryApi } from '@/api/bpm/category'
import * as ModelApi from '@/api/bpm/model'
import CategoryForm from '../category/CategoryForm.vue'
import { cloneDeep } from 'lodash-es'
import CategoryDraggableModel from './CategoryDraggableModel.vue'
import ModelImportForm from './ModelImportForm.vue'
import { useFormCreate } from '@/plugins/formCreate'

defineOptions({ name: 'BpmModel' })

useFormCreate() // 按需安装 form-create，需在渲染表单之前

const { push } = useRouter()
const message = useMessage() // 消息弹窗
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(true)
/**
 * 是否 category 正处于排序状态。
 *
 * @since 1.0.0
 */
const isCategorySorting = ref(false)
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  name: undefined
})
/**
 * 按照 category 分组的数据。
 *
 * @since 1.0.0
 */
const categoryGroup: any = ref([])
const sortableIds = computed(() =>
  categoryGroup.value.map((item: { id: EntityId }) => item.id).filter(Boolean)
)
/**
 * 原始数据。
 *
 * @since 1.0.0
 */
const originalData: any = ref([])
const modelImportFormRef = ref<InstanceType<typeof ModelImportForm>>()

/**
 * 按当前筛选条件重新查询列表。
 *
 * @since 1.0.0
 */
const handleQuery = () => {
  getList()
}

/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param id - 记录编号
 * @since 1.0.0
 */
const openForm = (type: string, id?: EntityId) => {
  if (type === 'create') {
    push({ name: 'BpmModelCreate' })
  } else {
    push({
      name: 'BpmModelUpdate',
      params: { id, type }
    })
  }
}

/**
 * 流程表单的详情按钮操作。
 *
 * @since 1.0.0
 */
const formDetailVisible = ref(false)
const formDetailPreview = ref({
  rule: [],
  option: {}
})

/**
 * 右上角设置按钮。
 *
 * @param command - 操作命令
 * @since 1.0.0
 */
const handleCommand = (command: string) => {
  switch (command) {
    case 'handleCategoryAdd':
      handleCategoryAdd()
      break
    case 'handleCategorySort':
      handleCategorySort()
      break
    default:
      break
  }
}

/**
 * 新建分类。
 *
 * @since 1.0.0
 */
const categoryFormRef = ref()
/**
 * 处理分类添加。
 *
 * @since 1.0.0
 */
const handleCategoryAdd = () => {
  categoryFormRef.value.open('create')
}

/**
 * 分类排序的提交。
 *
 * @since 1.0.0
 */
const handleCategorySort = () => {
  // 保存初始数据
  originalData.value = cloneDeep(categoryGroup.value)
  isCategorySorting.value = true
}

/**
 * 分类排序的取消。
 *
 * @since 1.0.0
 */
const handleCategorySortCancel = () => {
  // 恢复初始数据
  categoryGroup.value = cloneDeep(originalData.value)
  isCategorySorting.value = false
}

/**
 * 分类排序的保存。
 *
 * @since 1.0.0
 */
const handleCategorySortSubmit = async () => {
  // 保存排序
  await CategoryApi.updateCategorySortBatch(sortableIds.value)
  isCategorySorting.value = false
  message.success('排序分类成功')
  await getList()
}

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    const [models, categories] = await Promise.all([
      ModelApi.getModelList(queryParams.name),
      CategoryApi.getCategorySimpleList()
    ])
    // 分类名称可以重复或调整，模型归属以分类编码为准。导入的模型可能尚未分配分类。
    const remaining = new Set<{ category?: string }>(models)
    const groups = categories.map((category: { code: string }) => {
      const modelList = models.filter(
        (model: { category?: string }) => model.category === category.code
      )
      modelList.forEach((model: { category?: string }) => remaining.delete(model))
      return { ...category, modelList }
    })
    if (remaining.size) {
      groups.push({ id: '', name: '未分类', modelList: [...remaining] })
    }
    categoryGroup.value = queryParams.name
      ? groups.filter((group: { modelList: unknown[] }) => group.modelList.length)
      : groups
  } finally {
    loading.value = false
  }
}

/** 初始化 **/
onActivated(() => {
  getList()
})
</script>

<style lang="scss" scoped>
:deep() {
  .el-table--fit .el-table__inner-wrapper::before {
    height: 0;
  }

  .el-card {
    border-radius: 8px;
  }

  .el-form--inline .el-form-item {
    margin-right: 10px;
  }

  .el-divider--horizontal {
    margin-top: 6px;
  }
}
</style>

<style scoped lang="scss">
.model-heading {
  gap: 12px;
  padding: 8px;
}

.model-toolbar {
  gap: 8px;

  @media (width <= 640px) {
    .model-search {
      flex-basis: 100%;
    }

    .el-input {
      width: 100% !important;
    }
  }

  .el-form-item {
    margin: 0;
  }
}
</style>
