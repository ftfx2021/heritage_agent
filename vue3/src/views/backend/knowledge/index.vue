<template>
  <div class="knowledge-management">
    <!-- 统计卡片 -->
    <a-row :gutter="20" class="stats-row">
      <a-col :span="6">
        <a-card hoverable class="stat-card">
          <div class="stat-content">
            <div class="stat-icon total">
              <FileTextOutlined />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPublished || 0 }}</div>
              <div class="stat-label">总文档数</div>
            </div>
          </div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable class="stat-card">
          <div class="stat-content">
            <div class="stat-icon success">
              <CheckCircleOutlined />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.successfullyVectorized || 0 }}</div>
              <div class="stat-label">已向量化</div>
            </div>
          </div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable class="stat-card">
          <div class="stat-content">
            <div class="stat-icon pending">
              <ClockCircleOutlined />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingVectorization || 0 }}</div>
              <div class="stat-label">待向量化</div>
            </div>
          </div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable class="stat-card">
          <div class="stat-content">
            <div class="stat-icon error">
              <CloseCircleOutlined />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.failedVectorization || 0 }}</div>
              <div class="stat-label">向量化失败</div>
            </div>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 操作栏 -->
    <a-card class="search-card">
      <a-row :gutter="16">
        <a-col :span="5">
          <a-input v-model:value="searchForm.region" placeholder="地域" allow-clear />
        </a-col>
        <a-col :span="4">
          <a-select v-model:value="searchForm.status" placeholder="状态" allow-clear style="width: 100%">
            <a-select-option :value="1">已发布</a-select-option>
            <a-select-option :value="0">草稿</a-select-option>
          </a-select>
        </a-col>
        <a-col :span="15">
          <a-space wrap>
            <a-button type="primary" @click="handleSearch">
              <SearchOutlined /> 搜索
            </a-button>
            <a-button @click="handleReset">
              <ReloadOutlined /> 重置
            </a-button>
            <a-button type="primary" style="background: #52c41a; border-color: #52c41a" @click="handleAdd">
              <PlusOutlined /> 新增
            </a-button>
            <a-upload
              :before-upload="() => false"
              :show-upload-list="false"
              accept=".md"
              :multiple="true"
              @change="handleFileChange"
            >
              <a-button><UploadOutlined /> 上传MD文件</a-button>
            </a-upload>
            <a-button type="primary" style="background: #faad14; border-color: #faad14" 
              @click="handleVectorizeAll" :loading="vectorizing">
              <CloudUploadOutlined /> 批量向量化
            </a-button>
            <a-button @click="handleSyncFromDb" :loading="syncing">
              <SyncOutlined /> 同步到向量库
            </a-button>
          </a-space>
        </a-col>
      </a-row>
    </a-card>

    <!-- 数据表格 -->
    <a-card class="table-card">
      <a-table :data-source="tableData" :loading="loading" :pagination="false" row-key="id" :scroll="{ x: 1200 }">
        <a-table-column title="标题" data-index="title" :width="200" :ellipsis="true" />
        <a-table-column title="地域" data-index="region" :width="120" />
        <a-table-column title="类别" data-index="category" :width="120" />
        <a-table-column title="状态" :width="100">
          <template #default="{ record }">
            <a-tag :color="record.status === 1 ? 'green' : 'default'">
              {{ record.status === 1 ? '已发布' : '草稿' }}
            </a-tag>
          </template>
        </a-table-column>
        <a-table-column title="向量化状态" :width="120">
          <template #default="{ record }">
            <a-tag :color="getVectorStatusColor(record.vectorizedStatus)">
              {{ getVectorStatusText(record.vectorizedStatus) }}
            </a-tag>
          </template>
        </a-table-column>
        <a-table-column title="创建时间" data-index="createTime" :width="180" />
        <a-table-column title="操作" :width="280" fixed="right">
          <template #default="{ record }">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button type="link" size="small" style="color: #52c41a" @click="handleVectorize(record)"
                :disabled="record.vectorizedStatus === 1 || record.vectorizedStatus === 2">
                向量化
              </a-button>
              <a-button type="link" size="small" style="color: #faad14" @click="handleResetVector(record)">重置</a-button>
              <a-popconfirm title="确定删除该知识文档？删除后向量数据也会被清除。" @confirm="handleDelete(record)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </a-table-column>
      </a-table>

      <div class="pagination-wrapper">
        <a-pagination
          v-model:current="pagination.page"
          v-model:pageSize="pagination.size"
          :total="pagination.total"
          :show-size-changer="true"
          :page-size-options="['10', '20', '50']"
          show-total
          @change="handlePageChange"
          @showSizeChange="handleSizeChange"
        />
      </div>
    </a-card>

    <!-- 新增/编辑对话框 -->
    <a-modal v-model:open="dialogVisible" :title="dialogTitle" width="800px" :destroy-on-close="true"
      @ok="handleSubmit" :confirm-loading="submitting">
      <a-form :model="formData" :rules="formRules" ref="formRef" :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入标题" />
        </a-form-item>
        <a-form-item label="地域" name="region">
          <a-input v-model:value="formData.region" placeholder="请输入地域" />
        </a-form-item>
        <a-form-item label="时期/朝代">
          <a-input v-model:value="formData.period" placeholder="如：唐代,宋代" />
        </a-form-item>
        <a-form-item label="类别标签">
          <a-input v-model:value="formData.category" placeholder="如：传统技艺,传统美术" />
        </a-form-item>
        <a-form-item label="内容" name="content">
          <RichTextEditor v-model="formData.content" placeholder="请输入内容" height="400px" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  FileTextOutlined, CheckCircleOutlined, ClockCircleOutlined, CloseCircleOutlined,
  SearchOutlined, ReloadOutlined, PlusOutlined, UploadOutlined,
  CloudUploadOutlined, SyncOutlined
} from '@ant-design/icons-vue'
import request from '@/utils/request'
import RichTextEditor from '@/components/common/RichTextEditor.vue'

const loading = ref(false)
const vectorizing = ref(false)
const syncing = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增知识文档')
const formRef = ref(null)
const stats = ref({})
const searchForm = reactive({ region: '', status: null })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref([])

const formData = reactive({
  id: null, title: '', region: '', period: '', category: '', content: ''
})
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const getVectorStatusColor = (status) => {
  const map = { 0: 'default', 1: 'orange', 2: 'green', '-1': 'red' }
  return map[status] || 'default'
}
const getVectorStatusText = (status) => {
  const map = { 0: '未向量化', 1: '向量化中', 2: '已向量化', '-1': '失败' }
  return map[status] || '未知'
}

const loadStats = () => {
  request.get('/heritage-knowledge/stats', {}, {
    showDefaultMsg: false,
    onSuccess: (res) => { stats.value = res || {} }
  })
}

const loadData = () => {
  loading.value = true
  const params = {
    page: pagination.page,
    size: pagination.size,
    region: searchForm.region || undefined,
    status: searchForm.status
  }
  request.get('/heritage-knowledge/list', params, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      tableData.value = res?.records || []
      pagination.total = res?.total || 0
      loading.value = false
    },
    onError: () => {
      tableData.value = []
      pagination.total = 0
      loading.value = false
    }
  })
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { searchForm.region = ''; searchForm.status = null; handleSearch() }
const handleSizeChange = (current, size) => { pagination.size = size; loadData() }
const handlePageChange = (page) => { pagination.page = page; loadData() }

const handleAdd = () => {
  dialogTitle.value = '新增知识文档'
  Object.assign(formData, { id: null, title: '', region: '', period: '', category: '', content: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑知识文档'
  request.get(`/heritage-knowledge/${row.id}`, {}, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      Object.assign(formData, res)
      dialogVisible.value = true
    }
  })
}

const handleSubmit = () => {
  formRef.value?.validate().then(() => {
    submitting.value = true
    if (formData.id) {
      request.put(`/heritage-knowledge/${formData.id}`, formData, {
        successMsg: '更新成功',
        onSuccess: () => { dialogVisible.value = false; loadData(); loadStats(); submitting.value = false },
        onError: () => { submitting.value = false }
      })
    } else {
      request.post('/heritage-knowledge', formData, {
        successMsg: '新增成功',
        onSuccess: () => { dialogVisible.value = false; loadData(); loadStats(); submitting.value = false },
        onError: () => { submitting.value = false }
      })
    }
  }).catch(() => {})
}

const handleDelete = (row) => {
  request.delete(`/heritage-knowledge/${row.id}`, {
    successMsg: '删除成功',
    onSuccess: () => { loadData(); loadStats() }
  })
}

const handleVectorize = (row) => {
  request.post(`/heritage-knowledge/${row.id}/vectorize`, {}, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      message.success(`向量化完成，生成 ${res?.chunks || 0} 个分块`)
      loadData(); loadStats()
    },
    onError: () => {
      message.error('向量化失败，请检查文档内容或向量数据库连接')
      loadData(); loadStats()
    }
  })
}

const handleResetVector = (row) => {
  request.post(`/heritage-knowledge/${row.id}/reset-vectorize`, {}, {
    successMsg: '重置成功',
    onSuccess: () => { loadData(); loadStats() }
  })
}

const handleVectorizeAll = () => {
  vectorizing.value = true
  request.post('/heritage-knowledge/vectorize/all?incrementalOnly=true', {}, {
    successMsg: '批量向量化任务已启动',
    onSuccess: () => { setTimeout(() => { loadData(); loadStats() }, 2000); vectorizing.value = false },
    onError: () => { vectorizing.value = false }
  })
}

const handleSyncFromDb = () => {
  syncing.value = true
  request.post('/heritage-knowledge/sync-from-db?incrementalOnly=true', {}, {
    successMsg: '同步任务已启动',
    onSuccess: () => { setTimeout(() => { loadData(); loadStats() }, 2000); syncing.value = false },
    onError: () => { syncing.value = false }
  })
}

const handleFileChange = (info) => {
  const file = info.file
  if (!file.name.toLowerCase().endsWith('.md')) {
    message.warning('请选择 .md 格式的文件')
    return
  }
  const fd = new FormData()
  fd.append('file', file)
  request.post('/heritage-knowledge/upload', fd, {
    headers: { 'Content-Type': 'multipart/form-data' },
    transformRequest: [(data) => data],
    successMsg: '上传成功',
    onSuccess: () => { loadData(); loadStats() }
  })
}

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.knowledge-management { padding: 20px; }
.stats-row { margin-bottom: 20px; }
.stat-card .stat-content { display: flex; align-items: center; }
.stat-icon {
  width: 60px; height: 60px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; margin-right: 15px;
}
.stat-icon.total { background: #e6f7ff; color: #1890ff; }
.stat-icon.success { background: #f6ffed; color: #52c41a; }
.stat-icon.pending { background: #fffbe6; color: #faad14; }
.stat-icon.error { background: #fff2f0; color: #ff4d4f; }
.stat-info .stat-value { font-size: 28px; font-weight: 600; color: #333; }
.stat-info .stat-label { font-size: 14px; color: #999; }
.search-card, .table-card { margin-bottom: 20px; }
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
