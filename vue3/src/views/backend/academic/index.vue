<template>
  <div class="academic-page">
    <div class="page-header">
      <h2>学术管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增学术</a-button>
    </div>

    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="关键词">
          <a-input v-model:value="searchForm.keyword" placeholder="标题关键词" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="类别">
          <a-select v-model:value="searchForm.category" placeholder="请选择" allow-clear style="width: 140px">
            <a-select-option v-for="c in categoryOptions" :key="c.value" :value="c.value">{{ c.label }}</a-select-option>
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
          <template v-if="column.key === 'cover'">
            <img v-if="record.coverUrl" :src="record.coverUrl" style="width:60px;height:40px;object-fit:cover;border-radius:4px;" />
            <span v-else style="color:#999">无</span>
          </template>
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
    <a-modal :title="modalTitle" :open="modalVisible" @ok="handleSubmit" @cancel="handleCancel" :confirm-loading="submitLoading" width="800px">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 4 }" :wrapper-col="{ span: 19 }">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入标题" :maxlength="500" />
        </a-form-item>
        <a-form-item label="类别" name="category">
          <a-select v-model:value="formData.category" placeholder="请选择类别">
            <a-select-option v-for="c in categoryOptions" :key="c.value" :value="c.value">{{ c.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="摘要" name="summary">
          <a-textarea v-model:value="formData.summary" placeholder="请输入摘要" :rows="3" :maxlength="1000" show-count />
        </a-form-item>
        <a-form-item label="封面图片" name="coverUrl">
          <a-upload v-model:file-list="coverFileList" :before-upload="handleCoverUpload" :remove="handleRemoveCover" accept="image/*" :max-count="1" list-type="picture-card" :show-upload-list="{ showPreviewIcon: false }">
            <div v-if="coverFileList.length < 1">
              <PlusOutlined />
              <div style="margin-top:8px">上传封面</div>
            </div>
          </a-upload>
        </a-form-item>
        <a-form-item label="作者" name="author">
          <a-input v-model:value="formData.author" placeholder="请输入作者" :maxlength="100" />
        </a-form-item>
        <a-form-item label="来源" name="source">
          <a-input v-model:value="formData.source" placeholder="请输入来源" :maxlength="200" />
        </a-form-item>
        <a-form-item label="内容" name="content">
          <RichTextEditor v-model="formData.content" placeholder="请输入内容" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { getAcademicPage, createAcademic, updateAcademic, deleteAcademic, updateAcademicStatus } from '@/api/AcademicApi'
import { uploadSimpleFile } from '@/api/FileApi'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const coverFileList = ref([])

const categoryOptions = [
  { value: 1, label: '论坛' },
  { value: 2, label: '调研' },
  { value: 3, label: '访谈' },
  { value: 4, label: '学科建设' },
]

const searchForm = reactive({ keyword: '', category: undefined, status: undefined })
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })

const formData = reactive({
  id: null, title: '', category: undefined, summary: '', coverUrl: '', content: '', author: '', source: ''
})

const formRules = {
  title: [{ required: true, message: '请输入标题' }],
  category: [{ required: true, message: '请选择类别' }],
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '封面', key: 'cover', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '类别', dataIndex: 'categoryDesc', key: 'categoryDesc', width: 100 },
  { title: '作者', dataIndex: 'author', key: 'author', width: 100 },
  { title: '来源', dataIndex: 'source', key: 'source', width: 120 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 140 },
]

const modalTitle = computed(() => isEdit.value ? '编辑学术' : '新增学术')

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getAcademicPage({
      current: pagination.current, size: pagination.pageSize,
      keyword: searchForm.keyword || undefined,
      category: searchForm.category, status: searchForm.status
    }, { showDefaultMsg: false })
    tableData.value = data.records || []
    pagination.total = Number(data.total) || 0
  } finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { keyword: '', category: undefined, status: undefined }); handleSearch() }
const handleTableChange = (p) => { pagination.current = p.current; pagination.pageSize = p.pageSize; fetchData() }

const resetForm = () => {
  Object.assign(formData, { id: null, title: '', category: undefined, summary: '', coverUrl: '', content: '', author: '', source: '' })
  coverFileList.value = []
}

const showCreateModal = () => { resetForm(); isEdit.value = false; modalVisible.value = true }
const showEditModal = (record) => {
  isEdit.value = true
  Object.assign(formData, { id: record.id, title: record.title, category: record.category, summary: record.summary, coverUrl: record.coverUrl || '', content: record.content || '', author: record.author || '', source: record.source || '' })
  coverFileList.value = record.coverUrl ? [{ uid: '-1', name: 'cover', status: 'done', url: record.coverUrl }] : []
  modalVisible.value = true
}

const handleCoverUpload = async (file) => {
  if (file.size / 1024 / 1024 > 5) { message.error('图片大小不能超过5MB'); return false }
  await uploadSimpleFile(file, 'IMG', {
    onSuccess: (path) => {
      formData.coverUrl = path
      coverFileList.value = [{ uid: '-1', name: file.name, status: 'done', url: path.startsWith('/') ? path : '/' + path }]
      message.success('封面上传成功')
    },
    onError: () => { message.error('封面上传失败'); coverFileList.value = [] },
    successMsg: false
  })
  return false
}
const handleRemoveCover = () => { formData.coverUrl = ''; coverFileList.value = [] }

const handleSubmit = async () => {
  try {
    await formRef.value.validateFields()
    submitLoading.value = true
    if (isEdit.value) { await updateAcademic({ ...formData }) }
    else { await createAcademic({ ...formData }) }
    modalVisible.value = false; fetchData()
  } catch (e) { /* validation */ }
  finally { submitLoading.value = false }
}
const handleCancel = () => { modalVisible.value = false }
const handleDelete = async (id) => { await deleteAcademic(id); fetchData() }
const handleStatusChange = async (id, status) => { await updateAcademicStatus(id, status); fetchData() }

fetchData()
</script>

<style scoped>
.academic-page { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-card { margin-bottom: 16px; }
.status-text { margin-left: 8px; font-size: 12px; color: #999; }
</style>
