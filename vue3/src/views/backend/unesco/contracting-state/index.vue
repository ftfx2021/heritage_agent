<template>
  <div class="cs-page">
    <div class="page-header">
      <h2>缔约国管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增缔约国</a-button>
    </div>
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="国家名称">
          <a-input v-model:value="searchForm.name" placeholder="请输入国家名称" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="请选择" allow-clear style="width: 120px">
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
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showEditModal(record)">编辑</a-button>
              <a-popconfirm title="确定要删除吗？" @confirm="handleDelete(record.id)" ok-text="确定" cancel-text="取消">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal :title="modalTitle" :open="modalVisible" @ok="handleSubmit" @cancel="handleCancel" :confirm-loading="submitLoading" width="600px">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 17 }">
        <a-form-item label="国家或地区" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入国家或地区名称" :maxlength="200" />
        </a-form-item>
        <a-form-item label="文书交存日期" name="depositDate">
          <a-date-picker v-model:value="formData.depositDate" style="width: 100%" value-format="YYYY-MM-DD" />
        </a-form-item>
        <a-form-item label="文书类型" name="documentType">
          <a-select v-model:value="formData.documentType" placeholder="请选择文书类型" allow-clear>
            <a-select-option value="批准">批准</a-select-option>
            <a-select-option value="接受">接受</a-select-option>
            <a-select-option value="加入">加入</a-select-option>
            <a-select-option value="核准">核准</a-select-option>
          </a-select>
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
import {
  getContractingStatePage, createContractingState, updateContractingState,
  deleteContractingState, updateContractingStateStatus
} from '@/api/ContractingStateApi'

const loading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const currentEditId = ref(null)

const searchForm = reactive({ name: '', status: null })
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
})
const formData = reactive({ name: '', depositDate: null, documentType: null, status: 1 })
const formRules = {
  name: [{ required: true, message: '请输入国家或地区名称', trigger: 'blur' }]
}
const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '国家或地区', dataIndex: 'name', key: 'name', ellipsis: true },
  { title: '文书交存日期', dataIndex: 'depositDate', key: 'depositDate', width: 140 },
  { title: '文书类型', dataIndex: 'documentType', key: 'documentType', width: 100 },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]
const modalTitle = computed(() => isEdit.value ? '编辑缔约国' : '新增缔约国')

onMounted(() => { fetchList() })

const fetchList = () => {
  loading.value = true
  getContractingStatePage({
    current: pagination.current, size: pagination.pageSize,
    name: searchForm.name || null, status: searchForm.status
  }, {
    onSuccess: (res) => { tableData.value = res.records || []; pagination.total = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}
const handleSearch = () => { pagination.current = 1; fetchList() }
const handleReset = () => { searchForm.name = ''; searchForm.status = null; pagination.current = 1; fetchList() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList() }

const resetForm = () => {
  Object.assign(formData, { name: '', depositDate: null, documentType: null, status: 1 })
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate() }
}
const showCreateModal = () => { isEdit.value = false; currentEditId.value = null; modalVisible.value = true; nextTick(() => resetForm()) }
const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true
  nextTick(() => {
    Object.assign(formData, { name: record.name, depositDate: record.depositDate, documentType: record.documentType, status: record.status })
    if (formRef.value) formRef.value.clearValidate()
  })
}
const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true
    const params = { ...formData }
    if (isEdit.value) params.id = currentEditId.value
    const apiCall = isEdit.value ? updateContractingState : createContractingState
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => { submitLoading.value = false; modalVisible.value = false; fetchList() },
      onError: (e) => { message.error((isEdit.value ? '更新' : '创建') + '失败：' + e.message); submitLoading.value = false }
    })
  })
}
const handleCancel = () => { modalVisible.value = false }
const handleStatusChange = (id, status) => {
  updateContractingStateStatus(id, status, { successMsg: status === 1 ? '启用成功' : '禁用成功', onSuccess: () => fetchList(), onError: (e) => message.error('更新状态失败：' + e.message) })
}
const handleDelete = (id) => {
  deleteContractingState(id, { successMsg: '删除成功', onSuccess: () => fetchList(), onError: (e) => message.error('删除失败：' + e.message) })
}
</script>

<style scoped>
.cs-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
