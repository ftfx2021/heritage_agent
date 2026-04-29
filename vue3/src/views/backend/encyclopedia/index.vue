<template>
  <div class="encyclopedia-page">
    <div class="page-header">
      <h2>百科管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增百科</a-button>
    </div>

    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="关键词">
          <a-input v-model:value="searchForm.keyword" placeholder="标题关键词" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="类型">
          <a-select v-model:value="searchForm.type" placeholder="请选择" allow-clear style="width: 130px" @change="handleTypeChange">
            <a-select-option :value="1">申报指南</a-select-option>
            <a-select-option :value="2">知识窗</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="子类型">
          <a-select v-model:value="searchForm.subType" placeholder="请选择" allow-clear style="width: 160px">
            <a-select-option v-for="opt in currentSubTypeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="请选择" allow-clear style="width: 100px">
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch"><SearchOutlined /> 查询</a-button>
            <a-button @click="handleReset"><ReloadOutlined /> 重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card>
      <a-table :columns="columns" :data-source="tableData" :pagination="pagination" :loading="loading" row-key="id" @change="handleTableChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-switch :checked="record.status === 1" @change="(c) => handleStatusChange(record.id, c ? 1 : 0)" />
            <span class="status-text">{{ record.statusDesc }}</span>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showEditModal(record)">编辑</a-button>
              <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal :title="modalTitle" :open="modalVisible" @ok="handleSubmit" @cancel="handleCancel" :confirm-loading="submitLoading" width="960px">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 4 }" :wrapper-col="{ span: 19 }">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入标题" :maxlength="500" />
        </a-form-item>
        <a-form-item label="类型" name="type">
          <a-select v-model:value="formData.type" placeholder="请选择类型" @change="handleFormTypeChange">
            <a-select-option :value="1">申报指南</a-select-option>
            <a-select-option :value="2">知识窗</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="子类型" name="subType">
          <a-select v-model:value="formData.subType" placeholder="请选择子类型">
            <a-select-option v-for="opt in formSubTypeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="排序" name="sortOrder">
          <a-input-number v-model:value="formData.sortOrder" :min="0" placeholder="排序序号" style="width: 200px" />
        </a-form-item>
        <a-form-item label="关键词" name="keywords" v-if="formData.type === 2">
          <a-input v-model:value="formData.keywords" placeholder="请输入关键词" :maxlength="500" />
        </a-form-item>
        <!-- 申报指南字段 -->
        <template v-if="formData.type === 1">
          <a-form-item label="相关程序" name="procedureText">
            <RichTextEditor v-model="formData.procedureText" placeholder="请输入相关程序" height="250px" />
          </a-form-item>
          <a-form-item label="所需材料" name="materialText">
            <RichTextEditor v-model="formData.materialText" placeholder="请输入所需材料" height="250px" />
          </a-form-item>
          <a-form-item label="工作要求" name="requirementText">
            <RichTextEditor v-model="formData.requirementText" placeholder="请输入工作要求" height="250px" />
          </a-form-item>
        </template>
        <!-- 知识窗字段 -->
        <a-form-item label="详细内容" name="content" v-if="formData.type === 2">
          <RichTextEditor v-model="formData.content" placeholder="请输入详细内容" height="400px" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { getEncyclopediaPage, createEncyclopedia, updateEncyclopedia, deleteEncyclopedia, updateEncyclopediaStatus } from '@/api/EncyclopediaApi'
import RichTextEditor from '@/components/common/RichTextEditor.vue'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const applyGuideSubTypes = [
  { value: 1, label: '联合国教科文项目' },
  { value: 2, label: '国家级非遗代表性项目' },
  { value: 3, label: '国家级非遗代表性传承人' },
  { value: 4, label: '国家级文化生态保护区' },
]
const knowledgeSubTypes = [
  { value: 1, label: '专业知识' },
  { value: 2, label: '工作指南' },
]

const searchForm = reactive({ keyword: '', type: undefined, subType: undefined, status: undefined })
const pagination = reactive({ current: 1, pageSize: 10, total: 0, showSizeChanger: true, showTotal: t => `共 ${t} 条` })

const currentSubTypeOptions = computed(() => {
  if (searchForm.type === 1) return applyGuideSubTypes
  if (searchForm.type === 2) return knowledgeSubTypes
  return []
})

const formSubTypeOptions = computed(() => {
  if (formData.type === 1) return applyGuideSubTypes
  if (formData.type === 2) return knowledgeSubTypes
  return []
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '类型', dataIndex: 'typeDesc', key: 'typeDesc', width: 100 },
  { title: '子类型', dataIndex: 'subTypeDesc', key: 'subTypeDesc', width: 160 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 140 },
]

const formData = reactive({
  id: null, title: '', type: undefined, subType: undefined, sortOrder: 0,
  keywords: '', procedureText: '', materialText: '', requirementText: '', content: '', status: 1
})

const formRules = {
  title: [{ required: true, message: '请输入标题' }],
  type: [{ required: true, message: '请选择类型' }],
}

const modalTitle = computed(() => isEdit.value ? '编辑百科' : '新增百科')

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getEncyclopediaPage({
      current: pagination.current, size: pagination.pageSize,
      keyword: searchForm.keyword || undefined,
      type: searchForm.type, subType: searchForm.subType, status: searchForm.status
    })
    tableData.value = data.records || []
    pagination.total = Number(data.total) || 0
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; fetchData() }
const handleReset = () => {
  Object.assign(searchForm, { keyword: '', type: undefined, subType: undefined, status: undefined })
  handleSearch()
}
const handleTableChange = (p) => { pagination.current = p.current; pagination.pageSize = p.pageSize; fetchData() }
const handleTypeChange = () => { searchForm.subType = undefined }
const handleFormTypeChange = () => { formData.subType = undefined }

const showCreateModal = () => {
  isEdit.value = false
  Object.assign(formData, { id: null, title: '', type: undefined, subType: undefined, sortOrder: 0, keywords: '', procedureText: '', materialText: '', requirementText: '', content: '', status: 1 })
  modalVisible.value = true
}

const showEditModal = (record) => {
  isEdit.value = true
  Object.assign(formData, {
    id: record.id, title: record.title, type: record.type, subType: record.subType,
    sortOrder: record.sortOrder, keywords: record.keywords || '',
    procedureText: record.procedureText || '', materialText: record.materialText || '',
    requirementText: record.requirementText || '', content: record.content || '', status: record.status
  })
  modalVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validateFields()
    submitLoading.value = true
    if (isEdit.value) {
      await updateEncyclopedia({ ...formData })
    } else {
      await createEncyclopedia({ ...formData })
    }
    modalVisible.value = false
    fetchData()
  } catch (e) { console.error(e) }
  finally { submitLoading.value = false }
}

const handleCancel = () => { modalVisible.value = false }

const handleDelete = async (id) => {
  try { await deleteEncyclopedia(id); fetchData() } catch (e) { console.error(e) }
}

const handleStatusChange = async (id, status) => {
  try { await updateEncyclopediaStatus(id, status); fetchData() } catch (e) { console.error(e) }
}

fetchData()
</script>

<style scoped>
.encyclopedia-page { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 20px; color: #333; }
.search-card { margin-bottom: 16px; }
.status-text { margin-left: 8px; font-size: 13px; }
</style>
