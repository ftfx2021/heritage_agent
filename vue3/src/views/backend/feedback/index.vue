<template>
  <div class="feedback-management">
    <div class="page-header">
      <h2>反馈管理</h2>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form :model="searchForm" layout="inline">
        <a-form-item label="姓名">
          <a-input v-model:value="searchForm.name" placeholder="请输入姓名" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="请选择状态" allow-clear style="width: 120px">
            <a-select-option :value="0">未处理</a-select-option>
            <a-select-option :value="1">已处理</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch"><i class="fas fa-search"></i> 搜索</a-button>
            <a-button @click="handleReset"><i class="fas fa-redo"></i> 重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>

    <!-- 数据表格 -->
    <div class="table-section">
      <a-table :columns="columns" :data-source="tableData" :loading="loading" :pagination="pagination"
        @change="handleTableChange" row-key="id">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'content'">
            <a-tooltip :title="record.content">
              <span>{{ record.content?.length > 40 ? record.content.slice(0, 40) + '...' : record.content }}</span>
            </a-tooltip>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'orange'">{{ record.status === 1 ? '已处理' : '未处理' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleView(record)">查看</a-button>
              <a-button v-if="record.status === 0" type="link" size="small" @click="handleReply(record)">回复</a-button>
              <a-popconfirm title="确定要删除此反馈吗？" ok-text="确定" cancel-text="取消" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 查看详情弹窗 -->
    <a-modal v-model:open="viewVisible" title="反馈详情" width="600px" :footer="null">
      <a-descriptions :column="1" bordered size="small">
        <a-descriptions-item label="姓名">{{ viewRecord?.name }}</a-descriptions-item>
        <a-descriptions-item label="邮箱">{{ viewRecord?.email }}</a-descriptions-item>
        <a-descriptions-item label="留言内容">{{ viewRecord?.content }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="viewRecord?.status === 1 ? 'green' : 'orange'">{{ viewRecord?.status === 1 ? '已处理' : '未处理' }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item v-if="viewRecord?.reply" label="回复内容">{{ viewRecord.reply }}</a-descriptions-item>
        <a-descriptions-item label="提交时间">{{ viewRecord?.createTime }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 回复弹窗 -->
    <a-modal v-model:open="replyVisible" title="回复反馈" width="600px" @ok="handleReplyOk">
      <p style="margin-bottom:8px;color:#666;">留言内容：{{ replyRecord?.content }}</p>
      <a-textarea v-model:value="replyContent" placeholder="请输入回复内容" :rows="4" :maxlength="2000" show-count />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getFeedbackPage, replyFeedback, deleteFeedback } from '@/api/FeedbackApi'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ name: '', status: undefined })
const pagination = reactive({ current: 1, pageSize: 10, total: 0, showSizeChanger: true, showTotal: (total) => `共 ${total} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '姓名', dataIndex: 'name', key: 'name', width: 100 },
  { title: '邮箱', dataIndex: 'email', key: 'email', width: 180, ellipsis: true },
  { title: '留言内容', key: 'content' },
  { title: '状态', key: 'status', width: 90 },
  { title: '提交时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 180 }
]

const viewVisible = ref(false)
const viewRecord = ref(null)
const replyVisible = ref(false)
const replyRecord = ref(null)
const replyContent = ref('')

const loadData = () => {
  loading.value = true
  getFeedbackPage({
    current: pagination.current,
    size: pagination.pageSize,
    name: searchForm.name || undefined,
    status: searchForm.status
  }, {
    onSuccess: (data) => {
      tableData.value = data.records || []
      pagination.total = data.total || 0
      loading.value = false
    },
    onError: () => { loading.value = false }
  })
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.name = ''; searchForm.status = undefined; pagination.current = 1; loadData() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; loadData() }

const handleView = (record) => { viewRecord.value = record; viewVisible.value = true }
const handleReply = (record) => { replyRecord.value = record; replyContent.value = ''; replyVisible.value = true }

const handleReplyOk = () => {
  if (!replyContent.value.trim()) { message.warning('请输入回复内容'); return }
  replyFeedback({ id: replyRecord.value.id, reply: replyContent.value }, {
    onSuccess: () => { replyVisible.value = false; loadData() },
    successMsg: '回复成功'
  })
}

const handleDelete = (id) => {
  deleteFeedback({ id }, { onSuccess: () => loadData(), successMsg: '删除成功' })
}

onMounted(() => { loadData() })
</script>

<style scoped>
.feedback-management { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-section { margin-bottom: 16px; padding: 16px; background: #fff; border-radius: 8px; }
.table-section { background: #fff; border-radius: 8px; padding: 16px; }
</style>
