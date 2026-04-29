<template>
  <div class="policy-page">
    <div class="page-header">
      <h2>政策法规管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <PlusOutlined />
        新增政策
      </a-button>
    </div>

    <!-- 搜索 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="关键词">
          <a-input v-model:value="searchForm.keyword" placeholder="请输入标题关键词" allow-clear style="width: 180px" />
        </a-form-item>
        <a-form-item label="大类">
          <a-select v-model:value="searchForm.majorCategory" placeholder="请选择" allow-clear style="width: 180px">
            <a-select-option v-for="item in majorCategoryOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="级别">
          <a-select v-model:value="searchForm.level" placeholder="请选择" allow-clear style="width: 120px">
            <a-select-option v-for="item in levelOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="小类">
          <a-select v-model:value="searchForm.subCategory" placeholder="请选择" allow-clear style="width: 120px">
            <a-select-option v-for="item in subCategoryOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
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
              <a-popconfirm title="确定要删除这条政策吗？" @confirm="handleDelete(record.id)" ok-text="确定" cancel-text="取消">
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
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 19 }"
      >
        <a-form-item label="政策标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入政策标题" :maxlength="500" />
        </a-form-item>
        <a-form-item label="大类" name="majorCategory">
          <a-select v-model:value="formData.majorCategory" placeholder="请选择大类">
            <a-select-option v-for="item in majorCategoryOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="级别" name="level">
          <a-select v-model:value="formData.level" placeholder="请选择级别">
            <a-select-option v-for="item in levelOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="小类" name="subCategory">
          <a-select v-model:value="formData.subCategory" placeholder="请选择小类">
            <a-select-option v-for="item in subCategoryOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="发布年份" name="publishYear">
          <a-input-number v-model:value="formData.publishYear" placeholder="请输入年份" :min="1900" :max="2100" style="width: 100%" />
        </a-form-item>
        <a-form-item label="来源" name="source">
          <a-input v-model:value="formData.source" placeholder="请输入来源" :maxlength="200" />
        </a-form-item>
        <a-form-item label="编辑人员" name="editor">
          <a-input v-model:value="formData.editor" placeholder="请输入编辑人员" :maxlength="100" />
        </a-form-item>
        <a-form-item label="政策内容" name="content">
          <RichTextEditor v-model="formData.content" placeholder="请输入政策内容" />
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
  getPolicyPage,
  createPolicy,
  updatePolicy,
  deletePolicy,
  updatePolicyStatus
} from '@/api/PolicyApi';

// 枚举选项
const majorCategoryOptions = [
  { value: 1, label: '国内法规文件' },
  { value: 2, label: '联合国教科文组织文件' },
  { value: 3, label: '重要论述' }
];
const levelOptions = [
  { value: 1, label: '国级' },
  { value: 2, label: '部级' },
  { value: 3, label: '地方' },
  { value: 4, label: '其他' }
];
const subCategoryOptions = [
  { value: 1, label: '法律' },
  { value: 2, label: '法规' },
  { value: 3, label: '规章' },
  { value: 4, label: '文件' },
  { value: 5, label: '讲话' }
];

const loading = ref(false);
const tableData = ref([]);
const modalVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref();
const isEdit = ref(false);
const currentEditId = ref(null);

const searchForm = reactive({ keyword: '', majorCategory: null, level: null, subCategory: null, status: null });
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
});

const formData = reactive({
  title: '', majorCategory: null, level: null, subCategory: null,
  publishYear: null, content: '', editor: '', source: '', status: 1
});

const formRules = {
  title: [{ required: true, message: '请输入政策标题', trigger: 'blur' }],
  majorCategory: [{ required: true, message: '请选择大类', trigger: 'change', type: 'number' }],
  level: [{ required: true, message: '请选择级别', trigger: 'change', type: 'number' }],
  subCategory: [{ required: true, message: '请选择小类', trigger: 'change', type: 'number' }],
  publishYear: [{ required: true, message: '请输入发布年份', trigger: 'change', type: 'number' }]
};

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '大类', dataIndex: 'majorCategoryDesc', key: 'majorCategoryDesc', width: 180 },
  { title: '级别', dataIndex: 'levelDesc', key: 'levelDesc', width: 80 },
  { title: '小类', dataIndex: 'subCategoryDesc', key: 'subCategoryDesc', width: 80 },
  { title: '年份', dataIndex: 'publishYear', key: 'publishYear', width: 80 },
  { title: '来源', dataIndex: 'source', key: 'source', width: 120, ellipsis: true },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
];

const modalTitle = computed(() => isEdit.value ? '编辑政策' : '新增政策');

onMounted(() => { fetchList(); });

const fetchList = () => {
  loading.value = true;
  getPolicyPage({
    current: pagination.current,
    size: pagination.pageSize,
    keyword: searchForm.keyword || null,
    majorCategory: searchForm.majorCategory,
    level: searchForm.level,
    subCategory: searchForm.subCategory,
    status: searchForm.status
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
  Object.assign(searchForm, { keyword: '', majorCategory: null, level: null, subCategory: null, status: null });
  pagination.current = 1; fetchList();
};
const handleTableChange = (pag) => {
  pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList();
};

const resetForm = () => {
  Object.assign(formData, {
    title: '', majorCategory: null, level: null, subCategory: null,
    publishYear: null, content: '', editor: '', source: '', status: 1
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
      title: record.title,
      majorCategory: record.majorCategory,
      level: record.level,
      subCategory: record.subCategory,
      publishYear: record.publishYear,
      content: record.content || '',
      editor: record.editor || '',
      source: record.source || '',
      status: record.status
    });
    if (formRef.value) formRef.value.clearValidate();
  });
};

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true;
    const params = { ...formData };
    if (isEdit.value) params.id = currentEditId.value;

    const apiCall = isEdit.value ? updatePolicy : createPolicy;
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
  updatePolicyStatus(id, status, {
    successMsg: status === 1 ? '启用成功' : '禁用成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('更新状态失败：' + error.message)
  });
};

const handleDelete = (id) => {
  deletePolicy(id, {
    successMsg: '删除成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('删除失败：' + error.message)
  });
};
</script>

<style scoped>
.policy-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
