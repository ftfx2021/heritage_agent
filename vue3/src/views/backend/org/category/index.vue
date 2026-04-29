<template>
  <div class="org-category-page">
    <div class="page-header">
      <h2>机构分类管理</h2>
      <a-button type="primary" @click="showCreateModal(null)">
        <PlusOutlined />
        新增一级分类
      </a-button>
    </div>

    <a-card>
      <a-table
        :columns="columns"
        :data-source="treeData"
        :loading="loading"
        row-key="id"
        :pagination="false"
        default-expand-all-rows
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-switch
              :checked="record.status === 1"
              @change="(checked) => handleStatusChange(record.id, checked ? 1 : 0)"
              :loading="record.statusLoading"
            />
            <span class="status-text">{{ record.status === 1 ? '启用' : '禁用' }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button
                v-if="!record.parentId"
                type="link"
                size="small"
                @click="showCreateModal(record.id)"
              >
                添加子分类
              </a-button>
              <a-button type="link" size="small" @click="showEditModal(record)">
                编辑
              </a-button>
              <a-popconfirm
                title="确定要删除这个分类吗？"
                @confirm="handleDelete(record.id)"
                ok-text="确定"
                cancel-text="取消"
              >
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
      width="500px"
    >
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="父分类" v-if="formData.parentId">
          <a-input :value="parentName" disabled />
        </a-form-item>
        <a-form-item label="分类名称" name="name">
          <a-input
            v-model:value="formData.name"
            placeholder="请输入分类名称"
            :maxlength="100"
          />
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number v-model:value="formData.sort" :min="0" :max="999" placeholder="越小越靠前" style="width: 100%" />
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
import { PlusOutlined } from '@ant-design/icons-vue';
import {
  getOrgCategoryTree,
  createOrgCategory,
  updateOrgCategory,
  deleteOrgCategory,
  updateOrgCategoryStatus
} from '@/api/OrgCategoryApi';

const loading = ref(false);
const treeData = ref([]);
const modalVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref();
const isEdit = ref(false);
const currentEditId = ref(null);
const parentName = ref('');

const formData = reactive({
  parentId: null,
  name: '',
  sort: 0,
  status: 1
});

const formRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 100, message: '分类名称长度不能超过100个字符', trigger: 'blur' }
  ]
};

const columns = [
  { title: '分类名称', dataIndex: 'name', key: 'name', width: 250 },
  { title: '排序', dataIndex: 'sort', key: 'sort', width: 80 },
  { title: '状态', key: 'status', width: 120 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 220 }
];

const modalTitle = computed(() => {
  if (isEdit.value) return '编辑分类';
  return formData.parentId ? '新增二级分类' : '新增一级分类';
});

onMounted(() => { fetchTree(); });

const fetchTree = () => {
  loading.value = true;
  getOrgCategoryTree({
    onSuccess: (data) => {
      treeData.value = data || [];
      loading.value = false;
    },
    onError: () => { loading.value = false; }
  });
};

const showCreateModal = (parentId) => {
  isEdit.value = false;
  currentEditId.value = null;
  modalVisible.value = true;
  if (parentId) {
    const parent = treeData.value.find(item => item.id === parentId);
    parentName.value = parent ? parent.name : '';
  }
  nextTick(() => {
    Object.assign(formData, { parentId, name: '', sort: 0, status: 1 });
    if (formRef.value) formRef.value.clearValidate();
  });
};

const showEditModal = (record) => {
  isEdit.value = true;
  currentEditId.value = record.id;
  modalVisible.value = true;
  if (record.parentId) {
    const parent = treeData.value.find(item => item.id === record.parentId);
    parentName.value = parent ? parent.name : '';
  }
  nextTick(() => {
    Object.assign(formData, {
      parentId: record.parentId,
      name: record.name,
      sort: record.sort || 0,
      status: record.status
    });
    if (formRef.value) formRef.value.clearValidate();
  });
};

const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true;
    const params = isEdit.value
      ? { ...formData, id: currentEditId.value }
      : { ...formData };

    const apiCall = isEdit.value ? updateOrgCategory : createOrgCategory;
    apiCall(params, {
      successMsg: isEdit.value ? '更新成功' : '创建成功',
      onSuccess: () => {
        submitLoading.value = false;
        modalVisible.value = false;
        fetchTree();
      },
      onError: (error) => {
        message.error((isEdit.value ? '更新' : '创建') + '失败：' + error.message);
        submitLoading.value = false;
      }
    });
  });
};

const handleCancel = () => { modalVisible.value = false; };

const handleStatusChange = (id, status) => {
  updateOrgCategoryStatus(id, status, {
    successMsg: status === 1 ? '启用成功' : '禁用成功',
    onSuccess: () => { fetchTree(); },
    onError: (error) => { message.error('更新状态失败：' + error.message); }
  });
};

const handleDelete = (id) => {
  deleteOrgCategory(id, {
    successMsg: '删除成功',
    onSuccess: () => { fetchTree(); },
    onError: (error) => { message.error('删除失败：' + error.message); }
  });
};
</script>

<style scoped>
.org-category-page { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; }
.status-text { margin-left: 8px; }
</style>
