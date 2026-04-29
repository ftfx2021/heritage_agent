<template>
  <div class="eco-page">
    <div class="page-header">
      <h2>国家级文化生态保护区管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <PlusOutlined />
        新增保护区
      </a-button>
    </div>

    <!-- 搜索 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="名称">
          <a-input v-model:value="searchForm.name" placeholder="请输入名称" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="地区">
          <a-input v-model:value="searchForm.region" placeholder="请输入地区" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="请选择状态" allow-clear style="width: 120px">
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

    <!-- 表格 -->
    <a-card>
      <a-table
        :columns="columns"
        :data-source="tableData"
        :pagination="pagination"
        :loading="loading"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-switch
              :checked="record.status === 1"
              @change="(checked) => handleStatusChange(record.id, checked ? 1 : 0)"
            />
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

    <!-- 新增/编辑弹窗 -->
    <a-modal
      :title="modalTitle"
      :open="modalVisible"
      @ok="handleSubmit"
      @cancel="handleCancel"
      :confirm-loading="submitLoading"
      width="800px"
    >
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 17 }">
        <a-form-item label="名称" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入名称" :maxlength="200" />
        </a-form-item>
        <a-form-item label="地区" name="region">
          <a-input v-model:value="formData.region" placeholder="请输入地区" :maxlength="200" />
        </a-form-item>
        <a-form-item label="实验区批复时间" name="experimentApprovalTime">
          <a-input v-model:value="formData.experimentApprovalTime" placeholder="请输入实验区批复时间" />
        </a-form-item>
        <a-form-item label="总体规划批复时间" name="planApprovalTime">
          <a-input v-model:value="formData.planApprovalTime" placeholder="请输入总体规划批复时间" />
        </a-form-item>
        <a-form-item label="保护区批复时间" name="areaApprovalTime">
          <a-input v-model:value="formData.areaApprovalTime" placeholder="请输入保护区批复时间" />
        </a-form-item>
        <a-form-item label="县级单位数" name="countyUnitCount">
          <a-input-number v-model:value="formData.countyUnitCount" :min="0" placeholder="请输入" style="width: 100%" />
        </a-form-item>
        <a-form-item label="国家级项目数" name="nationalProjectCount">
          <a-input-number v-model:value="formData.nationalProjectCount" :min="0" placeholder="请输入" style="width: 100%" />
        </a-form-item>
        <a-form-item label="介绍" name="introduction">
          <RichTextEditor v-model="formData.introduction" placeholder="请输入介绍" />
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
import { ref, reactive, onMounted, computed, nextTick } from 'vue';
import { message } from 'ant-design-vue';
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue';
import RichTextEditor from '@/components/common/RichTextEditor.vue';
import {
  getEcoProtectionAreaPage,
  createEcoProtectionArea,
  updateEcoProtectionArea,
  deleteEcoProtectionArea,
  updateEcoProtectionAreaStatus
} from '@/api/EcoProtectionAreaApi';

const loading = ref(false);
const tableData = ref([]);
const modalVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref();
const isEdit = ref(false);
const currentEditId = ref(null);

const searchForm = reactive({ name: '', region: '', status: null });
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
});

const formData = reactive({
  name: '', region: '', experimentApprovalTime: '', planApprovalTime: '',
  areaApprovalTime: '', countyUnitCount: null, nationalProjectCount: null,
  introduction: '', status: 1
});

const formRules = {
  name: [
    { required: true, message: '请输入名称', trigger: 'blur' },
    { max: 200, message: '名称长度不能超过200个字符', trigger: 'blur' }
  ]
};

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '名称', dataIndex: 'name', key: 'name', ellipsis: true },
  { title: '地区', dataIndex: 'region', key: 'region', width: 120 },
  { title: '实验区批复时间', dataIndex: 'experimentApprovalTime', key: 'experimentApprovalTime', width: 140 },
  { title: '总体规划批复时间', dataIndex: 'planApprovalTime', key: 'planApprovalTime', width: 150 },
  { title: '保护区批复时间', dataIndex: 'areaApprovalTime', key: 'areaApprovalTime', width: 140 },
  { title: '县级单位数', dataIndex: 'countyUnitCount', key: 'countyUnitCount', width: 100 },
  { title: '国家级项目数', dataIndex: 'nationalProjectCount', key: 'nationalProjectCount', width: 110 },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
];

const modalTitle = computed(() => isEdit.value ? '编辑保护区' : '新增保护区');

onMounted(() => { fetchList(); });

const fetchList = () => {
  loading.value = true;
  getEcoProtectionAreaPage({
    current: pagination.current, size: pagination.pageSize,
    name: searchForm.name || null, region: searchForm.region || null, status: searchForm.status
  }, {
    onSuccess: (res) => {
      tableData.value = res.records || [];
      pagination.total = res.total || 0;
      loading.value = false;
    },
    onError: () => { loading.value = false; }
  });
};

const handleSearch = () => { pagination.current = 1; fetchList(); };
const handleReset = () => {
  searchForm.name = ''; searchForm.region = ''; searchForm.status = null;
  pagination.current = 1; fetchList();
};
const handleTableChange = (pag) => {
  pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList();
};

const resetForm = () => {
  Object.assign(formData, {
    name: '', region: '', experimentApprovalTime: '', planApprovalTime: '',
    areaApprovalTime: '', countyUnitCount: null, nationalProjectCount: null,
    introduction: '', status: 1
  });
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate(); }
};

const showCreateModal = () => {
  isEdit.value = false; currentEditId.value = null; modalVisible.value = true;
  nextTick(() => resetForm());
};

const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true;
  nextTick(() => {
    Object.assign(formData, {
      name: record.name, region: record.region || '',
      experimentApprovalTime: record.experimentApprovalTime || '',
      planApprovalTime: record.planApprovalTime || '',
      areaApprovalTime: record.areaApprovalTime || '',
      countyUnitCount: record.countyUnitCount,
      nationalProjectCount: record.nationalProjectCount,
      introduction: record.introduction || '', status: record.status
    });
    if (formRef.value) formRef.value.clearValidate();
  });
};

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true;
    const params = { ...formData };
    if (isEdit.value) params.id = currentEditId.value;

    const apiCall = isEdit.value ? updateEcoProtectionArea : createEcoProtectionArea;
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => { submitLoading.value = false; modalVisible.value = false; fetchList(); },
      onError: (error) => {
        message.error((isEdit.value ? '更新' : '创建') + '失败：' + error.message);
        submitLoading.value = false;
      }
    });
  });
};

const handleCancel = () => { modalVisible.value = false; };

const handleStatusChange = (id, status) => {
  updateEcoProtectionAreaStatus(id, status, {
    successMsg: status === 1 ? '启用成功' : '禁用成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('更新状态失败：' + error.message)
  });
};

const handleDelete = (id) => {
  deleteEcoProtectionArea(id, {
    successMsg: '删除成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('删除失败：' + error.message)
  });
};
</script>

<style scoped>
.eco-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
