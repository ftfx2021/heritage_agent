<template>
  <div class="demo-base-page">
    <div class="page-header">
      <h2>保护示范基地管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <PlusOutlined />
        新增基地
      </a-button>
    </div>

    <!-- 搜索 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="基地名称">
          <a-input v-model:value="searchForm.baseName" placeholder="请输入基地名称" allow-clear style="width: 200px" />
        </a-form-item>
        <a-form-item label="省份">
          <a-input v-model:value="searchForm.province" placeholder="请输入省份" allow-clear style="width: 160px" />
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
          <template v-if="column.key === 'heritageItemName'">
            <span>{{ record.heritageItemName || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'status'">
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
      width="700px"
    >
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 17 }">
        <a-form-item label="省（自治区、直辖市）" name="province">
          <a-input v-model:value="formData.province" placeholder="请输入省份" :maxlength="100" />
        </a-form-item>
        <a-form-item label="基地名称" name="baseName">
          <a-input v-model:value="formData.baseName" placeholder="请输入基地名称" :maxlength="200" />
        </a-form-item>
        <a-form-item label="项目类别" name="projectCategory">
          <a-select v-model:value="formData.projectCategory" placeholder="请选择项目类别" allow-clear style="width: 100%">
            <a-select-option v-for="cat in HERITAGE_CATEGORIES" :key="cat" :value="cat">{{ cat }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="国家级名录项目" name="heritageItemId">
          <a-select
            v-model:value="formData.heritageItemId"
            placeholder="请搜索并选择非遗项目"
            show-search
            allow-clear
            :filter-option="false"
            :options="heritageOptions"
            @search="handleHeritageSearch"
            style="width: 100%"
          />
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
import {
  getEcoDemoBasePage, createEcoDemoBase, updateEcoDemoBase,
  deleteEcoDemoBase, updateEcoDemoBaseStatus
} from '@/api/EcoDemoBaseApi';
import { getHeritageItemPage, HERITAGE_CATEGORIES } from '@/api/HeritageApi';

const loading = ref(false);
const tableData = ref([]);
const modalVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref();
const isEdit = ref(false);
const currentEditId = ref(null);
const heritageOptions = ref([]);

const searchForm = reactive({ baseName: '', province: '', status: null });
const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
});

const formData = reactive({
  province: '', baseName: '', projectCategory: '', heritageItemId: null, status: 1
});

const formRules = {
  baseName: [
    { required: true, message: '请输入基地名称', trigger: 'blur' },
    { max: 200, message: '基地名称长度不能超过200个字符', trigger: 'blur' }
  ]
};

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '省（自治区、直辖市）', dataIndex: 'province', key: 'province', width: 150 },
  { title: '基地名称', dataIndex: 'baseName', key: 'baseName', ellipsis: true },
  { title: '项目类别', dataIndex: 'projectCategory', key: 'projectCategory', width: 160 },
  { title: '国家级名录项目名称', key: 'heritageItemName', width: 200, ellipsis: true },
  { title: '状态', key: 'status', width: 120 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
];

const modalTitle = computed(() => isEdit.value ? '编辑基地' : '新增基地');

onMounted(() => { fetchList(); });

const fetchList = () => {
  loading.value = true;
  getEcoDemoBasePage({
    current: pagination.current, size: pagination.pageSize,
    baseName: searchForm.baseName || null, province: searchForm.province || null, status: searchForm.status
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
  searchForm.baseName = ''; searchForm.province = ''; searchForm.status = null;
  pagination.current = 1; fetchList();
};
const handleTableChange = (pag) => {
  pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchList();
};

const handleHeritageSearch = (val) => {
  if (!val || val.length < 1) { heritageOptions.value = []; return; }
  getHeritageItemPage({ currentPage: 1, size: 20, title: val, status: 2 }, {
    onSuccess: (res) => {
      heritageOptions.value = (res.records || []).map(item => ({
        value: item.id, label: item.title
      }));
    }
  });
};

const resetForm = () => {
  Object.assign(formData, { province: '', baseName: '', projectCategory: '', heritageItemId: null, status: 1 });
  heritageOptions.value = [];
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
      province: record.province || '', baseName: record.baseName,
      projectCategory: record.projectCategory || '',
      heritageItemId: record.heritageItemId || null, status: record.status
    });
    if (record.heritageItemId && record.heritageItemName) {
      heritageOptions.value = [{ value: record.heritageItemId, label: record.heritageItemName }];
    }
    if (formRef.value) formRef.value.clearValidate();
  });
};

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true;
    const params = { ...formData };
    if (isEdit.value) params.id = currentEditId.value;

    const apiCall = isEdit.value ? updateEcoDemoBase : createEcoDemoBase;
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
  updateEcoDemoBaseStatus(id, status, {
    successMsg: status === 1 ? '启用成功' : '禁用成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('更新状态失败：' + error.message)
  });
};

const handleDelete = (id) => {
  deleteEcoDemoBase(id, {
    successMsg: '删除成功',
    onSuccess: () => fetchList(),
    onError: (error) => message.error('删除失败：' + error.message)
  });
};
</script>

<style scoped>
.demo-base-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.search-card { margin-bottom: 24px; }
.status-text { margin-left: 8px; }
</style>
