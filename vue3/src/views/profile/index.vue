<template>
  <div class="profile-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">个人中心</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">个人中心</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="page-body">
      <div class="profile-tabs">
        <a-tabs v-model:activeKey="activeTab">
          <!-- 基本信息 Tab -->
          <a-tab-pane key="basic" tab="基本信息">
            <div class="profile-info">
              <div class="avatar-container">
                <a-avatar :size="100" :src="avatarUrl">
                  {{ userForm.name?.charAt(0) || 'U' }}
                </a-avatar>
                <a-upload
                  class="avatar-uploader"
                  :action="uploadAction"
                  :show-upload-list="false"
                  :custom-request="customUploadAvatar"
                  :before-upload="beforeAvatarUpload"
                >
                  <button class="filter-tag">更换头像</button>
                </a-upload>
              </div>

              <div class="info-form">
                <a-form
                  ref="userFormRef"
                  :model="userForm"
                  :rules="rules"
                  :label-col="{ span: 6 }"
                  :wrapper-col="{ span: 18 }"
                >
                  <a-form-item label="用户名" name="username">
                    <a-input v-model:value="userForm.username" disabled />
                  </a-form-item>
                  <a-form-item label="姓名" name="name">
                    <a-input v-model:value="userForm.name" />
                  </a-form-item>
                  <a-form-item label="性别" name="sex">
                    <a-radio-group v-model:value="userForm.sex">
                      <a-radio value="男">男</a-radio>
                      <a-radio value="女">女</a-radio>
                    </a-radio-group>
                  </a-form-item>
                  <a-form-item label="电子邮箱" name="email">
                    <a-input v-model:value="userForm.email" />
                  </a-form-item>
                  <a-form-item label="手机号码" name="phone">
                    <a-input v-model:value="userForm.phone" />
                  </a-form-item>
                  <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
                    <button class="filter-tag active" @click="submitUserInfo">保存修改</button>
                  </a-form-item>
                </a-form>
              </div>
            </div>
          </a-tab-pane>

          <!-- 我的作品 Tab -->
          <a-tab-pane key="heritage" tab="我的作品">
            <div class="heritage-section">
              <div class="heritage-actions">
                <a-space>
                  <button class="filter-tag active" @click="showCreateModal = true">
                    <i class="fas fa-plus"></i> 发布作品
                  </button>
                  <a-select
                    v-model:value="heritageFilter.status"
                    placeholder="筛选状态"
                    style="width: 120px"
                    allow-clear
                    @change="fetchMyHeritage"
                  >
                    <a-select-option :value="0">草稿</a-select-option>
                    <a-select-option :value="1">待审</a-select-option>
                    <a-select-option :value="2">已发布</a-select-option>
                    <a-select-option :value="3">下架</a-select-option>
                  </a-select>
                  <a-input-search
                    v-model:value="heritageFilter.keyword"
                    placeholder="搜索我的作品"
                    style="width: 200px"
                    @search="fetchMyHeritage"
                  />
                </a-space>
              </div>

              <div class="heritage-list">
                <a-spin :spinning="heritageLoading">
                  <div v-if="myHeritageList.length > 0" class="heritage-grid">
                    <div
                      v-for="item in myHeritageList"
                      :key="item.id"
                      class="heritage-item"
                    >
                      <div class="item-cover">
                        <img
                          v-if="getItemCoverUrl(item)"
                          :src="getItemCoverUrl(item)"
                          :alt="item.title"
                          @error="handleImageError"
                        />
                        <div v-else class="no-image">
                          <i class="fas fa-image"></i>
                        </div>
                        <div class="item-status">
                          <HeritageStatusTag
                            :status="item.status"
                            :status-name="item.statusName"
                          />
                        </div>
                      </div>
                      <div class="item-content">
                        <h4 class="item-title" :title="item.title">{{ item.title }}</h4>
                        <p class="item-category">{{ item.category }}</p>
                        <p class="item-time">{{ formatDate(item.createTime) }}</p>
                        <div class="item-actions">
                          <button class="filter-tag" @click="handleViewItem(item)">查看</button>
                          <button
                            v-if="canEdit(item)"
                            class="filter-tag active"
                            @click="handleEditItem(item)"
                          >编辑</button>
                          <a-popconfirm
                            title="确定要删除这个作品吗？"
                            @confirm="handleDeleteItem(item)"
                            v-if="canDelete(item)"
                          >
                            <button class="filter-tag" style="border-color:#D4282D;color:#D4282D">删除</button>
                          </a-popconfirm>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="empty-heritage">
                    <a-empty description="还没有发布任何作品">
                      <button class="filter-tag active" @click="showCreateModal = true">立即发布</button>
                    </a-empty>
                  </div>
                </a-spin>
              </div>

              <div v-if="heritageTotal > 0" class="heritage-pagination">
                <a-pagination
                  v-model:current="heritageFilter.currentPage"
                  v-model:pageSize="heritageFilter.size"
                  :total="heritageTotal"
                  show-size-changer
                  show-total
                  @change="fetchMyHeritage"
                  @showSizeChange="fetchMyHeritage"
                />
              </div>
            </div>
          </a-tab-pane>

          <!-- 收货地址 Tab -->
          <a-tab-pane key="address" tab="收货地址">
            <div class="address-section">
              <div class="address-list">
                <div
                  v-for="address in addressList"
                  :key="address.id"
                  class="address-card"
                  :class="{ 'default-address': address.isDefault }"
                >
                  <div class="address-header">
                    <div class="address-info">
                      <span class="receiver">{{ address.receiver }}</span>
                      <span class="phone">{{ address.phone }}</span>
                      <span v-if="address.isDefault" class="default-tag">默认</span>
                    </div>
                    <div class="address-ops">
                      <a class="table-link" @click="handleEditAddress(address)">编辑</a>
                      <a class="table-link danger" @click="handleDeleteAddress(address.id)">删除</a>
                      <a v-if="!address.isDefault" class="table-link" @click="handleSetDefaultAddress(address.id)">设为默认</a>
                    </div>
                  </div>
                  <div class="address-detail">{{ address.fullAddress }}</div>
                </div>

                <div class="add-address-card" @click="handleAddAddress">
                  <i class="fa fa-plus-circle"></i>
                  <span>添加新地址</span>
                </div>
              </div>
            </div>
          </a-tab-pane>

          <!-- 修改密码 Tab -->
          <a-tab-pane key="password" tab="修改密码">
            <a-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              :label-col="{ span: 6 }"
              :wrapper-col="{ span: 18 }"
              style="max-width: 500px; margin: 0 auto"
            >
              <a-form-item label="旧密码" name="oldPassword">
                <a-input-password v-model:value="passwordForm.oldPassword" placeholder="请输入旧密码" />
              </a-form-item>
              <a-form-item label="新密码" name="newPassword">
                <a-input-password v-model:value="passwordForm.newPassword" placeholder="请输入新密码" />
              </a-form-item>
              <a-form-item label="确认新密码" name="confirmPassword">
                <a-input-password v-model:value="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
              </a-form-item>
              <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
                <button class="filter-tag active" @click="submitPassword">修改密码</button>
              </a-form-item>
            </a-form>
          </a-tab-pane>
        </a-tabs>
      </div>
    </div>

    <!-- 创建作品模态框 -->
    <HeritageItemCreate
      v-model:open="showCreateModal"
      mode="user"
      @success="handleCreateSuccess"
    />

    <!-- 编辑作品模态框 -->
    <HeritageItemEdit
      v-model:open="showEditModal"
      :item-id="currentEditItemId"
      mode="user"
      @success="handleEditSuccess"
    />

    <!-- 地址编辑对话框 -->
    <a-modal
      v-model:open="addressModalVisible"
      :title="isEditAddress ? '编辑地址' : '添加地址'"
      @ok="handleSubmitAddress"
      @cancel="handleCancelAddress"
      width="600px"
    >
      <a-form
        ref="addressFormRef"
        :model="addressFormData"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="收货人" name="receiver" :rules="[{ required: true, message: '请输入收货人姓名' }]">
          <a-input v-model:value="addressFormData.receiver" placeholder="请输入收货人姓名" />
        </a-form-item>
        <a-form-item label="手机号" name="phone" :rules="[{ required: true, message: '请输入手机号' },{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }]">
          <a-input v-model:value="addressFormData.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="省" name="province" :rules="[{ required: true, message: '请输入省份' }]">
          <a-input v-model:value="addressFormData.province" placeholder="请输入省份" />
        </a-form-item>
        <a-form-item label="市" name="city" :rules="[{ required: true, message: '请输入城市' }]">
          <a-input v-model:value="addressFormData.city" placeholder="请输入城市" />
        </a-form-item>
        <a-form-item label="区/县" name="district" :rules="[{ required: true, message: '请输入区/县' }]">
          <a-input v-model:value="addressFormData.district" placeholder="请输入区/县" />
        </a-form-item>
        <a-form-item label="详细地址" name="detail" :rules="[{ required: true, message: '请输入详细地址' }]">
          <a-textarea v-model:value="addressFormData.detail" placeholder="请输入详细地址" :rows="3" />
        </a-form-item>
        <a-form-item label="设为默认" name="isDefault">
          <a-switch v-model:checked="addressFormData.isDefault" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from "vue";
import { message, Modal } from "ant-design-vue";
import { useUserStore } from "@/store/user";
import { useRouter } from "vue-router";
import request from "@/utils/request";
import { getCurrentUser, updateUser, updatePassword } from '@/api/user';
import { 
  getHeritageItemPage, 
  deleteHeritageItem 
} from '@/api/HeritageApi';
import {
  getUserAddressList,
  createAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress
} from '@/api/AddressApi';
import { formatLocalDate } from '@/utils/dateUtils';
import HeritageItemCreate from '@/components/common/HeritageItemCreate.vue';
import HeritageItemEdit from '@/components/common/HeritageItemEdit.vue';
import HeritageStatusTag from '@/components/common/HeritageStatusTag.vue';
import '@/styles/scroll-header.css';

const uploadAction = "#";
const userStore = useUserStore();
const router = useRouter();
const activeTab = ref("basic");

// ========== 我的作品相关数据 ==========
const showCreateModal = ref(false);
const showEditModal = ref(false);
const currentEditItemId = ref(null);
const heritageLoading = ref(false);
const myHeritageList = ref([]);
const heritageTotal = ref(0);

const heritageFilter = reactive({
  currentPage: 1,
  size: 12,
  status: null,
  keyword: '',
  creatorId: null
});

// ========== 收货地址相关数据 ==========
const addressList = ref([]);
const addressModalVisible = ref(false);
const isEditAddress = ref(false);
const addressFormRef = ref(null);
const addressFormData = reactive({
  id: null,
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
});

const userFormRef = ref(null);
const passwordFormRef = ref(null);

const userForm = reactive({
  id: "",
  username: "",
  name: "",
  email: "",
  phone: "",
  sex: "",
  avatar: "",
});

const avatarUrl = computed(() => {
  return userForm.avatar;
});

const passwordForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});

const rules = {
  name: [{ required: true, message: "请输入姓名", trigger: "blur" }],
  email: [
    { required: true, message: "请输入邮箱地址", trigger: "blur" },
    { type: "email", message: "请输入正确的邮箱地址", trigger: ["blur", "change"] },
  ],
  phone: [
    { required: false, trigger: "blur" },
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: ["blur", "change"] },
  ],
};

const passwordRules = {
  oldPassword: [
    { required: true, message: "请输入旧密码", trigger: "blur" },
    { min: 6, message: "密码长度不能小于6个字符", trigger: "blur" },
  ],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, message: "密码长度不能小于6个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请再次输入新密码", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error("两次输入的密码不一致"));
        } else {
          callback();
        }
      },
      trigger: ["blur", "change"],
    },
  ],
};

const getUserInfo = async () => {
  try {
    const data = await getCurrentUser();
    userStore.updateUserInfo(data);
    userForm.id = data.id || "";
    userForm.username = data.username || "";
    userForm.name = data.nickname || data.name || "";
    userForm.email = data.email || "";
    userForm.phone = data.phone || "";
    userForm.sex = data.sex || "男";
    userForm.avatar = data.avatar || "";
    heritageFilter.creatorId = data.id;
  } catch (error) {
    console.error("获取用户信息失败", error);
    message.error("获取用户信息失败");
  }
};

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === "image/jpeg";
  const isPNG = file.type === "image/png";
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isJPG && !isPNG) { message.error("头像只能是 JPG 或 PNG 格式!"); return false; }
  if (!isLt2M) { message.error("头像大小不能超过 2MB!"); return false; }
  return true;
};

const customUploadAvatar = async (options) => {
  try {
    const { file } = options;
    const formData = new FormData();
    formData.append("file", file);
    formData.append("businessType", "USER_AVATAR");
    formData.append("businessId", userForm.id.toString());
    formData.append("businessField", "avatar");
    formData.append("replaceOld", "true");
    const response = await request.post("/file/upload", formData, {
      headers: { 'Content-Type': 'multipart/form-data', Authorization: `Bearer ${userStore.token}` }
    });
    const avatarPath = response.filePath || response.path;
    userForm.avatar = avatarPath;
    await updateUserAvatar(avatarPath);
    options.onSuccess(response);
    message.success("头像上传成功");
  } catch (error) {
    options.onError(error);
    console.error("头像上传过程发生错误:", error);
    message.error("头像上传失败: " + (error.message || "未知错误"));
  }
};

const updateUserAvatar = async (avatarPath) => {
  try {
    const response = await updateUser(userForm.id, { avatar: avatarPath });
    userStore.updateUserInfo(response);
  } catch (error) {
    console.error("头像信息保存失败", error);
    message.error("头像信息保存失败");
    throw error;
  }
};

const submitUserInfo = async () => {
  if (!userFormRef.value) return;
  try {
    await userFormRef.value.validate();
    const response = await updateUser(userForm.id, {
      name: userForm.name, email: userForm.email, phone: userForm.phone, sex: userForm.sex,
    });
    userStore.updateUserInfo(response);
    message.success("个人信息更新成功!");
  } catch (error) {
    console.error("保存个人信息失败", error);
    message.error("保存个人信息失败: " + (error.message || "未知错误"));
  }
};

const submitPassword = async () => {
  if (!passwordFormRef.value) return;
  try {
    await passwordFormRef.value.validate();
    await updatePassword(userForm.id, {
      oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword,
    }, { successMsg: "密码修改成功，即将跳转到登录页", showDefaultMsg: true });
    passwordForm.oldPassword = "";
    passwordForm.newPassword = "";
    passwordForm.confirmPassword = "";
    Modal.info({
      title: "密码修改成功", content: "为了您的账户安全，请重新登录", okText: "确定",
      onOk: async () => { await userStore.logout(); window.location.href = "/auth/login"; }
    });
    setTimeout(async () => { await userStore.logout(); window.location.href = "/auth/login"; }, 3000);
  } catch (error) {
    console.error("密码修改失败", error);
    if (!error.errorFields) { message.error(error.message || "密码修改失败"); }
  }
};

watch(userForm, (newVal) => { console.log("用户表单数据变化:", newVal); }, { deep: true });

const fetchMyHeritage = () => {
  if (!heritageFilter.creatorId) return;
  heritageLoading.value = true;
  const params = {
    currentPage: heritageFilter.currentPage, size: heritageFilter.size,
    creatorId: heritageFilter.creatorId, title: heritageFilter.keyword || undefined,
    status: heritageFilter.status !== null ? heritageFilter.status : undefined,
    orderBy: 'create_time', orderDirection: 'desc'
  };
  getHeritageItemPage(params, {
    onSuccess: (res) => { myHeritageList.value = res.records || []; heritageTotal.value = res.total || 0; heritageLoading.value = false; },
    onError: () => { message.error('获取作品列表失败'); heritageLoading.value = false; }
  });
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  try { return formatLocalDate(new Date(dateStr)); } catch { return ''; }
};

const getItemCoverUrl = (item) => {
  if (item.coverImage) return item.coverImage;
  if (item.coverFileId) return `/api/file/preview/${item.coverFileId}`;
  if (item.mediaList && item.mediaList.length > 0) return item.mediaList[0].filePath;
  return null;
};

const handleImageError = (event) => {
  event.target.style.display = 'none';
  const noImageDiv = event.target.nextElementSibling;
  if (noImageDiv && noImageDiv.classList.contains('no-image')) noImageDiv.style.display = 'flex';
};

const canEdit = (item) => item.status === 0 || item.status === 1;
const canDelete = (item) => item.status === 0 || item.status === 3;
const handleViewItem = (item) => { router.push(`/heritage/${item.id}`); };
const handleEditItem = (item) => { currentEditItemId.value = item.id; showEditModal.value = true; };
const handleDeleteItem = (item) => {
  deleteHeritageItem({ itemId: item.id }, { successMsg: '作品删除成功', onSuccess: () => { fetchMyHeritage(); } });
};
const handleCreateSuccess = () => { fetchMyHeritage(); };
const handleEditSuccess = () => { fetchMyHeritage(); };

watch(activeTab, (newTab) => {
  if (newTab === 'heritage' && heritageFilter.creatorId) fetchMyHeritage();
  else if (newTab === 'address') loadAddressList();
});

const loadAddressList = () => {
  getUserAddressList({ onSuccess: (res) => { addressList.value = res || []; } });
};
const handleAddAddress = () => { isEditAddress.value = false; resetAddressForm(); addressModalVisible.value = true; };
const handleEditAddress = (address) => {
  isEditAddress.value = true;
  addressFormData.id = address.id; addressFormData.receiver = address.receiver;
  addressFormData.phone = address.phone; addressFormData.province = address.province;
  addressFormData.city = address.city; addressFormData.district = address.district;
  addressFormData.detail = address.detail; addressFormData.isDefault = address.isDefault;
  addressModalVisible.value = true;
};
const handleDeleteAddress = (addressId) => {
  Modal.confirm({ title: '确认删除', content: '确定要删除该收货地址吗？',
    onOk: () => { deleteAddress(addressId, { successMsg: '删除成功', onSuccess: () => { loadAddressList(); } }); }
  });
};
const handleSetDefaultAddress = (addressId) => {
  setDefaultAddress(addressId, { successMsg: '设置成功', onSuccess: () => { loadAddressList(); } });
};
const handleSubmitAddress = () => {
  addressFormRef.value.validate().then(() => {
    const params = {
      receiver: addressFormData.receiver, phone: addressFormData.phone,
      province: addressFormData.province, city: addressFormData.city,
      district: addressFormData.district, detail: addressFormData.detail,
      isDefault: addressFormData.isDefault
    };
    if (isEditAddress.value) {
      updateAddress(addressFormData.id, params, { successMsg: '更新成功', onSuccess: () => { addressModalVisible.value = false; loadAddressList(); } });
    } else {
      createAddress(params, { successMsg: '添加成功', onSuccess: () => { addressModalVisible.value = false; loadAddressList(); } });
    }
  });
};
const handleCancelAddress = () => { addressModalVisible.value = false; resetAddressForm(); };
const resetAddressForm = () => {
  addressFormData.id = null; addressFormData.receiver = ''; addressFormData.phone = '';
  addressFormData.province = ''; addressFormData.city = ''; addressFormData.district = '';
  addressFormData.detail = ''; addressFormData.isDefault = false;
  if (addressFormRef.value) addressFormRef.value.resetFields();
};

onMounted(() => {
  getUserInfo();
  const urlParams = new URLSearchParams(window.location.search);
  const tabParam = urlParams.get('tab');
  if (tabParam && ['basic', 'heritage', 'address', 'password'].includes(tabParam)) activeTab.value = tabParam;
});
</script>

<style scoped>
.profile-page { min-height: 100vh; }

/* Tabs 容器 */
.profile-tabs { border: 1px solid #e8e0d4; background: #fff; padding: 24px; }

/* Tabs 样式覆盖 */
:deep(.ant-tabs-tab) { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 15px; letter-spacing: 2px; color: #999; }
:deep(.ant-tabs-tab:hover) { color: #D4282D; }
:deep(.ant-tabs-tab-active .ant-tabs-tab-btn) { color: #D4282D; }
:deep(.ant-tabs-ink-bar) { background: #D4282D; }

/* 基本信息 */
.profile-info { display: flex; gap: 40px; }
@media (max-width: 768px) { .profile-info { flex-direction: column; } }

.avatar-container { display: flex; flex-direction: column; align-items: center; gap: 16px; padding: 24px; border: 1px solid #e8e0d4; background: #faf8f3; }
.avatar-uploader { text-align: center; }
.info-form { flex: 1; }

/* 表单输入框 */
:deep(.ant-input), :deep(.ant-input-password .ant-input) { border-color: #e8e0d4; background: #faf8f3; }
:deep(.ant-input:hover), :deep(.ant-input-password:hover .ant-input) { border-color: #D4282D; }
:deep(.ant-input:focus), :deep(.ant-input-affix-wrapper-focused) { border-color: #D4282D; box-shadow: 0 0 0 2px rgba(212,40,45,0.1); }
:deep(.ant-input-affix-wrapper) { border-color: #e8e0d4; background: #faf8f3; }
:deep(.ant-input-affix-wrapper:hover) { border-color: #D4282D; }
:deep(.ant-radio-checked .ant-radio-inner) { border-color: #D4282D; }
:deep(.ant-radio-checked .ant-radio-inner::after) { background: #D4282D; }
:deep(.ant-radio:hover .ant-radio-inner) { border-color: #D4282D; }
:deep(.ant-form-item-label > label) { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; color: #555; }

/* 我的作品 */
.heritage-section { padding: 0; }
.heritage-actions { margin-bottom: 24px; padding: 16px; border: 1px solid #e8e0d4; background: #faf8f3; }
.heritage-actions :deep(.ant-select .ant-select-selector) { border-color: #e8e0d4; }
.heritage-actions :deep(.ant-select:hover .ant-select-selector) { border-color: #D4282D; }
.heritage-actions :deep(.ant-input-affix-wrapper) { border-color: #e8e0d4; }
.heritage-actions :deep(.ant-input-affix-wrapper:hover) { border-color: #D4282D; }

.heritage-list { min-height: 300px; }
.heritage-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 24px; }

.heritage-item { background: #fff; overflow: hidden; border: 1px solid #e8e0d4; transition: border-color 0.3s; }
.heritage-item:hover { border-color: #D4282D; }

.item-cover { position: relative; height: 180px; overflow: hidden; background: #faf8f3; }
.item-cover img { width: 100%; height: 100%; object-fit: cover; }
.no-image { display: flex; align-items: center; justify-content: center; height: 100%; color: #ccc; font-size: 48px; }
.item-status { position: absolute; top: 8px; right: 8px; }

.item-content { padding: 14px; }
.item-title { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 15px; color: #2C2C2C; margin: 0 0 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; letter-spacing: 1px; }
.item-category { font-size: 13px; color: #999; margin: 0 0 4px; }
.item-time { font-size: 12px; color: #ccc; margin: 0 0 12px; }
.item-actions { display: flex; gap: 8px; justify-content: flex-end; }
.item-actions .filter-tag { padding: 4px 14px; font-size: 12px; }

.empty-heritage { text-align: center; padding: 60px 20px; border: 1px dashed #e8e0d4; }

.heritage-pagination { display: flex; justify-content: center; margin-top: 24px; }
.heritage-pagination :deep(.ant-pagination-item-active) { border-color: #D4282D; background: #D4282D; }
.heritage-pagination :deep(.ant-pagination-item-active a) { color: #fff; }

/* 收货地址 */
.address-section { padding: 0; }
.address-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 20px; }

.address-card { border: 1px solid #e8e0d4; background: #fff; padding: 16px; transition: border-color 0.3s; }
.address-card:hover { border-color: #D4282D; }
.default-address { border-color: #D4282D; background: #faf8f3; }

.address-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.address-info { display: flex; align-items: center; gap: 10px; }
.receiver { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; letter-spacing: 1px; }
.phone { color: #999; font-size: 14px; }
.default-tag { display: inline-block; font-size: 12px; color: #D4282D; border: 1px solid #D4282D; padding: 1px 8px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }

.address-ops { display: flex; gap: 12px; }
.table-link { color: #D4282D; cursor: pointer; font-size: 13px; letter-spacing: 1px; }
.table-link:hover { text-decoration: underline; }
.table-link.danger { color: #c5322d; }

.address-detail { color: #666; line-height: 1.6; font-size: 14px; }

.add-address-card { border: 2px dashed #e8e0d4; padding: 32px 16px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; cursor: pointer; color: #999; transition: border-color 0.3s, color 0.3s; }
.add-address-card:hover { border-color: #D4282D; color: #D4282D; }
.add-address-card i { font-size: 32px; }
.add-address-card span { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 14px; letter-spacing: 2px; }

/* Modal 样式 */
:deep(.ant-modal-header) { border-bottom: 1px solid #e8e0d4; }
:deep(.ant-modal-title) { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 2px; }
:deep(.ant-switch-checked) { background: #D4282D; }

/* 响应式 */
@media (max-width: 1024px) { .heritage-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 768px) {
  .heritage-grid { grid-template-columns: 1fr; }
  .address-list { grid-template-columns: 1fr; }
}
</style>
