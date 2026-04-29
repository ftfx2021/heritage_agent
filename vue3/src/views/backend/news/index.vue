<template>
  <div class="news-page">
    <div class="page-header">
      <h2>资讯管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增资讯</a-button>
    </div>

    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="关键词">
          <a-input v-model:value="searchForm.keyword" placeholder="标题关键词" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="大类">
          <a-select v-model:value="searchForm.category" placeholder="请选择" allow-clear style="width: 140px">
            <a-select-option v-for="c in categoryOptions" :key="c.value" :value="c.value">{{ c.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="推介">
          <a-select v-model:value="searchForm.isFeatured" placeholder="请选择" allow-clear style="width: 100px">
            <a-select-option :value="1">是</a-select-option>
            <a-select-option :value="0">否</a-select-option>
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
          <template v-if="column.key === 'isFeatured'">
            <a-switch :checked="record.isFeatured === 1" @change="(c) => handleFeaturedChange(record.id, c ? 1 : 0)" />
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
          <a-input v-model:value="formData.title" placeholder="请输入资讯标题" :maxlength="500" />
        </a-form-item>
        <a-form-item label="大类" name="category">
          <a-select v-model:value="formData.category" placeholder="请选择大类" @change="handleCategoryChange">
            <a-select-option v-for="c in categoryOptions" :key="c.value" :value="c.value">{{ c.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item v-if="formData.category === 1" label="子类" name="subCategory">
          <a-select v-model:value="formData.subCategory" placeholder="请选择子类">
            <a-select-option v-for="s in subCategoryOptions" :key="s.value" :value="s.value">{{ s.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="摘要" name="summary">
          <a-textarea v-model:value="formData.summary" placeholder="请输入摘要" :rows="3" :maxlength="500" show-count />
        </a-form-item>
        <a-form-item label="封面图片" name="coverUrl">
          <a-upload v-model:file-list="coverFileList" :before-upload="handleCoverUpload" :remove="handleRemoveCover" accept="image/*" :max-count="1" list-type="picture-card" :show-upload-list="{ showPreviewIcon: false }">
            <div v-if="coverFileList.length < 1">
              <PlusOutlined />
              <div style="margin-top:8px">上传封面</div>
            </div>
          </a-upload>
        </a-form-item>
        <a-form-item label="来源" name="source">
          <a-input v-model:value="formData.source" placeholder="请输入来源" :maxlength="200" />
        </a-form-item>
        <a-form-item label="编辑人员" name="editor">
          <a-input v-model:value="formData.editor" placeholder="请输入编辑人员" :maxlength="100" />
        </a-form-item>
        <a-form-item label="内容" name="content">
          <RichTextEditor v-model="formData.content" placeholder="请输入资讯内容" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="formData.status">
            <a-radio :value="1">启用</a-radio>
            <a-radio :value="0">禁用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
import { uploadSimpleFile } from '@/api/FileApi'
import { getNewsPage, createNews, updateNews, deleteNews, updateNewsStatus, updateNewsFeatured } from '@/api/NewsApi'

const categoryOptions = [
  { value: 1, label: '新闻动态' },
  { value: 2, label: '专题报道' },
  { value: 3, label: '通知公告' }
]
const subCategoryOptions = [
  { value: 1, label: '要闻' },
  { value: 2, label: '地方新闻' }
]

const loading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const currentEditId = ref(null)
const coverFileList = ref([])

const searchForm = reactive({ keyword: '', category: null, isFeatured: null, status: null })
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
})

const formData = reactive({
  title: '', category: null, subCategory: null, summary: '', coverUrl: '',
  content: '', editor: '', source: '', status: 1
})

const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择大类', trigger: 'change', type: 'number' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '封面', key: 'cover', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '大类', dataIndex: 'categoryDesc', key: 'categoryDesc', width: 100 },
  { title: '子类', dataIndex: 'subCategoryDesc', key: 'subCategoryDesc', width: 100 },
  { title: '推介', key: 'isFeatured', width: 80 },
  { title: '来源', dataIndex: 'source', key: 'source', width: 120, ellipsis: true },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]

const modalTitle = computed(() => isEdit.value ? '编辑资讯' : '新增资讯')

onMounted(() => { fetchList() })

const fetchList = () => {
  loading.value = true
  getNewsPage({
    current: pagination.current, size: pagination.pageSize,
    keyword: searchForm.keyword || null, category: searchForm.category,
    isFeatured: searchForm.isFeatured, status: searchForm.status
  }, {
    onSuccess: (res) => { tableData.value = res.records || []; pagination.total = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const handleSearch = () => { pagination.current = 1; fetchList() }
const handleReset = () => {
  Object.assign(searchForm, { keyword: '', category: null, isFeatured: null, status: null })
  pagination.current = 1; fetchList()
}
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList() }

const resetForm = () => {
  Object.assign(formData, { title: '', category: null, subCategory: null, summary: '', coverUrl: '', content: '', editor: '', source: '', status: 1 })
  coverFileList.value = []
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate() }
}

const handleCategoryChange = () => { if (formData.category !== 1) formData.subCategory = null }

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

const showCreateModal = () => {
  isEdit.value = false; currentEditId.value = null; modalVisible.value = true
  nextTick(() => resetForm())
}

const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true
  nextTick(() => {
    Object.assign(formData, {
      title: record.title, category: record.category, subCategory: record.subCategory,
      summary: record.summary || '', coverUrl: record.coverUrl || '',
      content: record.content || '', editor: record.editor || '', source: record.source || '', status: record.status
    })
    coverFileList.value = record.coverUrl ? [{ uid: '-1', name: '当前封面', status: 'done', url: record.coverUrl.startsWith('/') ? record.coverUrl : '/' + record.coverUrl }] : []
    if (formRef.value) formRef.value.clearValidate()
  })
}

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true
    const params = { ...formData }
    if (isEdit.value) params.id = currentEditId.value
    const apiCall = isEdit.value ? updateNews : createNews
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => { submitLoading.value = false; modalVisible.value = false; fetchList() },
      onError: (error) => { message.error((isEdit.value ? '更新' : '创建') + '失败：' + error.message); submitLoading.value = false }
    })
  })
}

const handleCancel = () => { modalVisible.value = false }

const handleStatusChange = (id, status) => {
  updateNewsStatus(id, status, { successMsg: status === 1 ? '启用成功' : '禁用成功', onSuccess: () => fetchList(), onError: (e) => message.error('更新状态失败：' + e.message) })
}

const handleFeaturedChange = (id, isFeatured) => {
  updateNewsFeatured(id, isFeatured, { successMsg: isFeatured === 1 ? '已设为推介' : '已取消推介', onSuccess: () => fetchList(), onError: (e) => message.error('更新推介失败：' + e.message) })
}

const handleDelete = (id) => {
  deleteNews(id, { successMsg: '删除成功', onSuccess: () => fetchList(), onError: (e) => message.error('删除失败：' + e.message) })
}
</script>

<style scoped>
.news-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
