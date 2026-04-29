<template>
  <div class="friendly-link-management">
    <div class="page-header">
      <h2>友情链接管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <template #icon><i class="fas fa-plus"></i></template>
        新增友链
      </a-button>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form :model="searchForm" layout="inline">
        <a-form-item label="名称">
          <a-input v-model:value="searchForm.name" placeholder="请输入名称" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="请选择状态" allow-clear style="width: 120px">
            <a-select-option :value="0">禁用</a-select-option>
            <a-select-option :value="1">启用</a-select-option>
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
          <template v-if="column.key === 'url'">
            <a :href="record.url" target="_blank" rel="noopener">{{ record.url }}</a>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">{{ record.status === 1 ? '启用' : '禁用' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm title="确定要删除此友链吗？" ok-text="确定" cancel-text="取消" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 创建/编辑弹窗 -->
    <a-modal v-model:open="isModalVisible" :title="modalTitle" width="600px" @ok="handleModalOk" @cancel="handleModalCancel">
      <a-form :model="formData" :label-col="{ span: 5 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="链接名称" required>
          <a-input v-model:value="formData.name" placeholder="请输入链接名称" />
        </a-form-item>
        <a-form-item label="链接地址" required>
          <a-input v-model:value="formData.url" placeholder="请输入链接地址，如 https://..." />
        </a-form-item>
        <a-form-item label="排序序号">
          <a-input-number v-model:value="formData.sortOrder" :min="0" :max="999" placeholder="越小越靠前" />
        </a-form-item>
        <a-form-item label="状态">
          <a-switch v-model:checked="formData.statusChecked" checked-children="启用" un-checked-children="禁用" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getFriendlyLinkPage, createFriendlyLink, updateFriendlyLink, deleteFriendlyLink } from '@/api/FriendlyLinkApi'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ name: '', status: undefined })
const pagination = reactive({ current: 1, pageSize: 10, total: 0, showSizeChanger: true, showTotal: (total) => `共 ${total} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '名称', dataIndex: 'name', key: 'name', ellipsis: true },
  { title: '链接地址', key: 'url', ellipsis: true },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 140 }
]

const isModalVisible = ref(false)
const modalTitle = ref('新增友链')
const isEdit = ref(false)
const editId = ref(null)

const formData = reactive({
  name: '',
  url: '',
  sortOrder: 0,
  statusChecked: true
})

const loadData = () => {
  loading.value = true
  getFriendlyLinkPage({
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

const resetForm = () => {
  formData.name = ''; formData.url = ''; formData.sortOrder = 0; formData.statusChecked = true
}

const showCreateModal = () => {
  resetForm(); isEdit.value = false; editId.value = null; modalTitle.value = '新增友链'; isModalVisible.value = true
}

const handleEdit = (record) => {
  isEdit.value = true; editId.value = record.id; modalTitle.value = '编辑友链'
  formData.name = record.name || ''; formData.url = record.url || ''
  formData.sortOrder = record.sortOrder || 0; formData.statusChecked = record.status === 1
  isModalVisible.value = true
}

const handleModalOk = () => {
  if (!formData.name) { message.warning('请输入链接名称'); return }
  if (!formData.url) { message.warning('请输入链接地址'); return }
  const params = {
    name: formData.name, url: formData.url,
    sortOrder: formData.sortOrder, status: formData.statusChecked ? 1 : 0
  }
  if (isEdit.value) {
    updateFriendlyLink({ id: editId.value, ...params }, {
      onSuccess: () => { isModalVisible.value = false; loadData() },
      successMsg: '更新成功'
    })
  } else {
    createFriendlyLink(params, {
      onSuccess: () => { isModalVisible.value = false; loadData() },
      successMsg: '创建成功'
    })
  }
}

const handleModalCancel = () => { isModalVisible.value = false }

const handleDelete = (id) => {
  deleteFriendlyLink({ id }, { onSuccess: () => loadData(), successMsg: '删除成功' })
}

onMounted(() => { loadData() })
</script>

<style scoped>
.friendly-link-management { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-section { margin-bottom: 16px; padding: 16px; background: #fff; border-radius: 8px; }
.table-section { background: #fff; border-radius: 8px; padding: 16px; }
</style>
