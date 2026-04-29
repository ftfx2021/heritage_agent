<template>
  <div class="org-page">
    <div class="page-header">
      <h2>机构管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <PlusOutlined />
        新增机构
      </a-button>
    </div>

    <!-- 搜索 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="机构名称">
          <a-input v-model:value="searchForm.name" placeholder="请输入机构名称" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="机构分类">
          <a-cascader
            v-model:value="searchForm.categoryIds"
            :options="categoryTreeOptions"
            placeholder="请选择分类"
            allow-clear
            change-on-select
            style="width: 220px"
          />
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
              <a-popconfirm title="确定要删除这个机构吗？" @confirm="handleDelete(record.id)" ok-text="确定" cancel-text="取消">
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
        <a-form-item label="机构名称" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入机构名称" :maxlength="200" />
        </a-form-item>
        <a-form-item label="机构分类" name="categoryIds">
          <a-cascader
            v-model:value="formData.categoryIds"
            :options="categoryTreeOptions"
            placeholder="请选择机构分类"
            style="width: 100%"
          />
        </a-form-item>
        <a-form-item label="机构介绍" name="introduction">
          <RichTextEditor v-model="formData.introduction" placeholder="请输入机构介绍" />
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
  getOrganizationPage,
  createOrganization,
  updateOrganization,
  deleteOrganization,
  updateOrganizationStatus
} from '@/api/OrganizationApi';
import { getOrgCategoryTree } from '@/api/OrgCategoryApi';

const loading = ref(false);
const tableData = ref([]);
const modalVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref();
const isEdit = ref(false);
const currentEditId = ref(null);
const categoryTreeOptions = ref([]);

const searchForm = reactive({ name: '', categoryIds: [], status: null });
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
});

const formData = reactive({
  name: '',
  categoryIds: [],
  introduction: '',
  status: 1
});

const formRules = {
  name: [
    { required: true, message: '请输入机构名称', trigger: 'blur' },
    { max: 200, message: '机构名称长度不能超过200个字符', trigger: 'blur' }
  ],
  categoryIds: [
    { required: true, message: '请选择机构分类', trigger: 'change', type: 'array', min: 1 }
  ]
};

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '机构名称', dataIndex: 'name', key: 'name', ellipsis: true },
  { title: '机构分类', dataIndex: 'categoryName', key: 'categoryName', width: 160 },
  { title: '状态', key: 'status', width: 120 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
];

const modalTitle = computed(() => isEdit.value ? '编辑机构' : '新增机构');

onMounted(() => {
  fetchCategoryTree();
  fetchList();
});

const fetchCategoryTree = () => {
  getOrgCategoryTree({
    onSuccess: (data) => {
      categoryTreeOptions.value = (data || []).map(item => ({
        value: item.id,
        label: item.name,
        children: (item.children || []).map(child => ({
          value: child.id,
          label: child.name
        }))
      }));
    }
  });
};

const fetchList = () => {
  loading.value = true;
  const categoryId = searchForm.categoryIds && searchForm.categoryIds.length > 0
    ? searchForm.categoryIds[searchForm.categoryIds.length - 1]
    : null;
  getOrganizationPage({
    current: pagination.current,
    size: pagination.pageSize,
    name: searchForm.name || null,
    categoryId,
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
  searchForm.name = ''; searchForm.categoryIds = []; searchForm.status = null;
  pagination.current = 1; fetchList();
};
const handleTableChange = (pag) => {
  pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList();
};

const resetForm = () => {
  Object.assign(formData, { name: '', categoryIds: [], introduction: '', status: 1 });
  if (formRef.value) { formRef.value.resetFields(); formRef.value.clearValidate(); }
};

const findCategoryPath = (categoryId) => {
  for (const parent of categoryTreeOptions.value) {
    if (parent.value === categoryId) return [parent.value];
    for (const child of (parent.children || [])) {
      if (child.value === categoryId) return [parent.value, child.value];
    }
  }
  return [];
};

const showCreateModal = () => {
  isEdit.value = false; currentEditId.value = null; modalVisible.value = true;
  nextTick(() => resetForm());
};

const showEditModal = (record) => {
  isEdit.value = true; currentEditId.value = record.id; modalVisible.value = true;
  nextTick(() => {
    Object.assign(formData, {
      name: record.name,
      categoryIds: findCategoryPath(record.categoryId),
      introduction: record.introduction || '',
      status: record.status
    });
    if (formRef.value) formRef.value.clearValidate();
  });
};

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true;
    const categoryId = formData.categoryIds[formData.categoryIds.length - 1];
    const params = {
      name: formData.name,
      categoryId,
      introduction: formData.introduction,
      status: formData.status
    };
    if (isEdit.value) params.id = currentEditId.value;

    const apiCall = isEdit.value ? updateOrganization : createOrganization;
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
  updateOrganizationStatus(id, status, {
    successMsg: status === 1 ? '启用成功' : '禁用成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('更新状态失败：' + error.message)
  });
};

const handleDelete = (id) => {
  deleteOrganization(id, {
    successMsg: '删除成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('删除失败：' + error.message)
  });
};
</script>

<style scoped>
.org-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
