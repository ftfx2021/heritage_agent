<template>
  <div class="registry-page">
    <div class="page-header">
      <h2>非遗名录管理</h2>
      <a-button type="primary" @click="showCreateModal"><PlusOutlined /> 新增名录</a-button>
    </div>
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="关键词">
          <a-input v-model:value="searchForm.keyword" placeholder="项目名称" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="申报方式">
          <a-select v-model:value="searchForm.declarationMethod" placeholder="请选择" allow-clear style="width: 120px">
            <a-select-option :value="1">联合申报</a-select-option>
            <a-select-option :value="2">单独申报</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="类型">
          <a-select v-model:value="searchForm.typeId" placeholder="请选择" allow-clear style="width: 200px">
            <a-select-option v-for="t in typeOptions" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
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
    <a-modal :title="modalTitle" :open="modalVisible" @ok="handleSubmit" @cancel="handleCancel" :confirm-loading="submitLoading" width="800px">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 5 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="项目名称" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入项目名称" :maxlength="500" />
        </a-form-item>
        <a-form-item label="封面图片" name="coverUrl">
          <a-upload v-model:file-list="coverFileList" :before-upload="handleCoverUpload" :remove="handleRemoveCover" accept="image/*" :max-count="1" list-type="picture-card" :show-upload-list="{ showPreviewIcon: false }">
            <div v-if="coverFileList.length < 1"><PlusOutlined /><div style="margin-top:8px">上传封面</div></div>
          </a-upload>
        </a-form-item>
        <a-form-item label="申报方式" name="declarationMethod">
          <a-select v-model:value="formData.declarationMethod" placeholder="请选择申报方式">
            <a-select-option :value="1">联合申报</a-select-option>
            <a-select-option :value="2">单独申报</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="列入年份" name="inscriptionYear">
          <a-input-number v-model:value="formData.inscriptionYear" :min="1900" :max="2100" style="width: 100%" placeholder="请输入列入年份" />
        </a-form-item>
        <a-form-item label="申报国家" name="declaringCountryId">
          <a-select v-model:value="formData.declaringCountryId" placeholder="请选择申报国家" allow-clear show-search :filter-option="filterOption">
            <a-select-option v-for="s in stateOptions" :key="s.id" :value="s.id">{{ s.name }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="类型" name="typeId">
          <a-select v-model:value="formData.typeId" placeholder="请选择类型">
            <a-select-option v-for="t in typeOptions" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="项目简介" name="introduction">
          <RichTextEditor v-model="formData.introduction" placeholder="请输入项目简介" />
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
import { getUnescoRegistryPage, createUnescoRegistry, updateUnescoRegistry, deleteUnescoRegistry, updateUnescoRegistryStatus } from '@/api/UnescoRegistryApi'
import { getEnabledContractingStates } from '@/api/ContractingStateApi'
import { getEnabledRegistryTypes } from '@/api/RegistryTypeApi'

const loading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const currentEditId = ref(null)
const coverFileList = ref([])
const stateOptions = ref([])
const typeOptions = ref([])

const searchForm = reactive({ keyword: '', declarationMethod: null, typeId: null, status: null })
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
})
const formData = reactive({
  name: '', coverUrl: '', declarationMethod: null, inscriptionYear: null,
  declaringCountryId: null, typeId: null, introduction: '', status: 1
})
const formRules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  declarationMethod: [{ required: true, message: '请选择申报方式', trigger: 'change', type: 'number' }],
  inscriptionYear: [{ required: true, message: '请输入列入年份', trigger: 'blur', type: 'number' }],
  typeId: [{ required: true, message: '请选择类型', trigger: 'change', type: 'number' }]
}
const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '封面', key: 'cover', width: 80 },
  { title: '项目名称', dataIndex: 'name', key: 'name', ellipsis: true },
  { title: '申报方式', dataIndex: 'declarationMethodDesc', key: 'declarationMethodDesc', width: 100 },
  { title: '列入年份', dataIndex: 'inscriptionYear', key: 'inscriptionYear', width: 90 },
  { title: '申报国家', dataIndex: 'declaringCountryName', key: 'declaringCountryName', width: 120 },
  { title: '类型', dataIndex: 'typeName', key: 'typeName', width: 200, ellipsis: true },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]
const modalTitle = computed(() => isEdit.value ? '编辑名录' : '新增名录')
const filterOption = (input, option) => {
  const label = option.label || option.children?.[0]?.children || ''
  return label.toLowerCase().includes(input.toLowerCase())
}

onMounted(() => { fetchList(); loadOptions() })

const loadOptions = () => {
  getEnabledContractingStates({ onSuccess: (data) => { stateOptions.value = data || [] } })
  getEnabledRegistryTypes({ onSuccess: (data) => { typeOptions.value = data || [] } })
}
const fetchList = () => {
  loading.value = true
  getUnescoRegistryPage({
    current: pagination.current, size: pagination.pageSize,
    keyword: searchForm.keyword || null, declarationMethod: searchForm.declarationMethod,
    typeId: searchForm.typeId, status: searchForm.status
  }, {
    onSuccess: (res) => { tableData.value = res.records || []; pagination.total = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}
const handleSearch = () => { pagination.current = 1; fetchList() }
const handleReset = () => {
  Object.assign(searchForm, { keyword: '', declarationMethod: null, typeId: null, status: null })
  pagination.current = 1; fetchList()
}
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList() }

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

const resetForm = () => {
  Object.assign(formData, { name: '', coverUrl: '', declarationMethod: null, inscriptionYear: null, declaringCountryId: null, typeId: null, introduction: '', status: 1 })
  coverFileList.value = []
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate() }
}
const showCreateModal = () => { isEdit.value = false; currentEditId.value = null; modalVisible.value = true; nextTick(() => resetForm()) }
const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true
  nextTick(() => {
    Object.assign(formData, {
      name: record.name, coverUrl: record.coverUrl || '', declarationMethod: record.declarationMethod,
      inscriptionYear: record.inscriptionYear, declaringCountryId: record.declaringCountryId,
      typeId: record.typeId, introduction: record.introduction || '', status: record.status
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
    const apiCall = isEdit.value ? updateUnescoRegistry : createUnescoRegistry
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => { submitLoading.value = false; modalVisible.value = false; fetchList() },
      onError: (e) => { message.error((isEdit.value ? '更新' : '创建') + '失败：' + e.message); submitLoading.value = false }
    })
  })
}
const handleCancel = () => { modalVisible.value = false }
const handleStatusChange = (id, status) => {
  updateUnescoRegistryStatus(id, status, { successMsg: status === 1 ? '启用成功' : '禁用成功', onSuccess: () => fetchList(), onError: (e) => message.error('更新状态失败：' + e.message) })
}
const handleDelete = (id) => {
  deleteUnescoRegistry(id, { successMsg: '删除成功', onSuccess: () => fetchList(), onError: (e) => message.error('删除失败：' + e.message) })
}
</script>

<style scoped>
.registry-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
