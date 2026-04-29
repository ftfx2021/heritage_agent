<template>
  <div class="rt-page">
    <div class="page-header">
      <h2>名册目录类型管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增类型</a-button>
    </div>
    <a-card>
      <a-table :columns="columns" :data-source="tableData" :loading="loading" row-key="id" :pagination="false">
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
    <a-modal :title="modalTitle" :open="modalVisible" @ok="handleSubmit" @cancel="handleCancel" :confirm-loading="submitLoading" width="500px">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 17 }">
        <a-form-item label="类型名称" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入类型名称" :maxlength="200" />
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number v-model:value="formData.sort" :min="0" style="width: 100%" />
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
import { PlusOutlined } from '@ant-design/icons-vue'
import { getAllRegistryTypes, createRegistryType, updateRegistryType, deleteRegistryType, updateRegistryTypeStatus } from '@/api/RegistryTypeApi'

const loading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const currentEditId = ref(null)

const formData = reactive({ name: '', sort: 0, status: 1 })
const formRules = { name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }] }
const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '类型名称', dataIndex: 'name', key: 'name' },
  { title: '排序', dataIndex: 'sort', key: 'sort', width: 80 },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]
const modalTitle = computed(() => isEdit.value ? '编辑类型' : '新增类型')

onMounted(() => { fetchList() })

const fetchList = () => {
  loading.value = true
  getAllRegistryTypes({
    onSuccess: (data) => { tableData.value = data || []; loading.value = false },
    onError: () => { loading.value = false }
  })
}
const resetForm = () => {
  Object.assign(formData, { name: '', sort: 0, status: 1 })
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate() }
}
const showCreateModal = () => { isEdit.value = false; currentEditId.value = null; modalVisible.value = true; nextTick(() => resetForm()) }
const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true
  nextTick(() => {
    Object.assign(formData, { name: record.name, sort: record.sort, status: record.status })
    if (formRef.value) formRef.value.clearValidate()
  })
}
const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true
    const params = { ...formData }
    if (isEdit.value) params.id = currentEditId.value
    const apiCall = isEdit.value ? updateRegistryType : createRegistryType
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => { submitLoading.value = false; modalVisible.value = false; fetchList() },
      onError: (e) => { message.error((isEdit.value ? '更新' : '创建') + '失败：' + e.message); submitLoading.value = false }
    })
  })
}
const handleCancel = () => { modalVisible.value = false }
const handleStatusChange = (id, status) => {
  updateRegistryTypeStatus(id, status, { successMsg: status === 1 ? '启用成功' : '禁用成功', onSuccess: () => fetchList(), onError: (e) => message.error('更新状态失败：' + e.message) })
}
const handleDelete = (id) => {
  deleteRegistryType(id, { successMsg: '删除成功', onSuccess: () => fetchList(), onError: (e) => message.error('删除失败：' + e.message) })
}
</script>

<style scoped>
.rt-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.status-text { margin-left: 8px; }
</style>
