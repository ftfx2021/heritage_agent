<template>
  <div class="carousel-management">
    <div class="page-header">
      <h2>轮播图管理</h2>
      <a-button type="primary" @click="showCreateModal">
        <template #icon><i class="fas fa-plus"></i></template>
        新增轮播图
      </a-button>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form :model="searchForm" layout="inline">
        <a-form-item label="标题">
          <a-input v-model:value="searchForm.title" placeholder="请输入标题" allow-clear style="width: 200px" />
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
          <template v-if="column.key === 'media'">
            <div v-if="record.mediaType === 'video'" class="media-preview">
              <video :src="getMediaPath(record.mediaUrl)" style="width:80px;height:50px;object-fit:cover;border-radius:4px;" muted />
              <a-tag color="blue" style="position:absolute;top:2px;right:2px;font-size:10px;">视频</a-tag>
            </div>
            <img v-else :src="getMediaPath(record.mediaUrl)" alt="轮播图" style="width:80px;height:50px;object-fit:cover;border-radius:4px;" />
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">{{ record.status === 1 ? '启用' : '禁用' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'linkUrl'">
            <span v-if="record.linkUrl">{{ record.linkUrl }}</span>
            <span v-else style="color:#999">无</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm title="确定要删除此轮播图吗？" ok-text="确定" cancel-text="取消" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 创建/编辑弹窗 -->
    <a-modal v-model:open="isModalVisible" :title="modalTitle" width="700px" @ok="handleModalOk" @cancel="handleModalCancel">
      <a-form :model="formData" :label-col="{ span: 5 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="标题">
          <a-input v-model:value="formData.title" placeholder="请输入标题（可留空）" />
        </a-form-item>
        <a-form-item label="描述">
          <a-input v-model:value="formData.description" placeholder="请输入描述（可留空）" />
        </a-form-item>
        <a-form-item label="媒体类型" required>
          <a-radio-group v-model:value="formData.mediaType" @change="handleMediaTypeChange">
            <a-radio value="image">图片</a-radio>
            <a-radio value="video">视频</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="媒体文件" required>
          <a-upload
            v-model:file-list="mediaFileList"
            :before-upload="handleMediaBeforeUpload"
            :remove="handleRemoveMedia"
            :accept="formData.mediaType === 'video' ? 'video/*' : 'image/*'"
            :max-count="1"
            list-type="picture-card"
            :show-upload-list="{ showPreviewIcon: false }"
          >
            <div v-if="mediaFileList.length < 1">
              <i class="fas fa-upload"></i>
              <div style="margin-top: 8px">上传{{ formData.mediaType === 'video' ? '视频' : '图片' }}</div>
            </div>
          </a-upload>
          <div style="color: #999; font-size: 12px; margin-top: 4px">
            {{ formData.mediaType === 'video' ? '支持MP4格式，建议不超过50MB' : '支持JPG、PNG格式，建议尺寸1920x600' }}
          </div>
        </a-form-item>
        <a-form-item label="跳转链接">
          <a-input v-model:value="formData.linkUrl" placeholder="请输入跳转链接，如 /heritage 或 https://..." />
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
import { getCarouselPage, createCarousel, updateCarousel, deleteCarousel } from '@/api/CarouselApi'
import { uploadSimpleFile } from '@/api/FileApi'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ title: '', status: undefined })
const pagination = reactive({ current: 1, pageSize: 10, total: 0, showSizeChanger: true, showTotal: (total) => `共 ${total} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '预览', key: 'media', width: 100 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '媒体类型', dataIndex: 'mediaType', key: 'mediaType', width: 80, customRender: ({ text }) => text === 'video' ? '视频' : '图片' },
  { title: '跳转链接', key: 'linkUrl', ellipsis: true },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 140 }
]

// 弹窗相关
const isModalVisible = ref(false)
const modalTitle = ref('新增轮播图')
const isEdit = ref(false)
const editId = ref(null)
const mediaFileList = ref([])

const formData = reactive({
  title: '',
  description: '',
  mediaType: 'image',
  mediaUrl: '',
  linkUrl: '',
  sortOrder: 0,
  statusChecked: true
})

const getMediaPath = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path.startsWith('/') ? path : '/' + path
}

const loadData = () => {
  loading.value = true
  getCarouselPage({
    current: pagination.current,
    size: pagination.pageSize,
    title: searchForm.title || undefined,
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
const handleReset = () => { searchForm.title = ''; searchForm.status = undefined; pagination.current = 1; loadData() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; loadData() }

const resetForm = () => {
  formData.title = ''; formData.description = ''; formData.mediaType = 'image'
  formData.mediaUrl = ''; formData.linkUrl = ''; formData.sortOrder = 0; formData.statusChecked = true
  mediaFileList.value = []
}

const showCreateModal = () => {
  resetForm(); isEdit.value = false; editId.value = null; modalTitle.value = '新增轮播图'; isModalVisible.value = true
}

const handleEdit = (record) => {
  isEdit.value = true; editId.value = record.id; modalTitle.value = '编辑轮播图'
  formData.title = record.title || ''; formData.description = record.description || ''
  formData.mediaType = record.mediaType || 'image'; formData.mediaUrl = record.mediaUrl || ''
  formData.linkUrl = record.linkUrl || ''; formData.sortOrder = record.sortOrder || 0
  formData.statusChecked = record.status === 1
  mediaFileList.value = record.mediaUrl ? [{ uid: '-1', name: '当前文件', status: 'done', url: getMediaPath(record.mediaUrl) }] : []
  isModalVisible.value = true
}

const handleMediaTypeChange = () => { mediaFileList.value = []; formData.mediaUrl = '' }

const handleMediaBeforeUpload = async (file) => {
  const maxSize = formData.mediaType === 'video' ? 50 : 5
  if (file.size / 1024 / 1024 > maxSize) {
    message.error(`文件大小不能超过${maxSize}MB`); return false
  }
  try {
    const fileType = formData.mediaType === 'video' ? 'VIDEO' : 'IMG'
    await uploadSimpleFile(file, fileType, {
      onSuccess: (path) => {
        formData.mediaUrl = path
        mediaFileList.value = [{ uid: '-1', name: file.name, status: 'done', url: getMediaPath(path) }]
        message.success('文件上传成功')
      },
      onError: () => { message.error('文件上传失败'); mediaFileList.value = [] },
      successMsg: false
    })
  } catch (e) { mediaFileList.value = [] }
  return false
}

const handleRemoveMedia = () => { formData.mediaUrl = ''; mediaFileList.value = [] }

const handleModalOk = () => {
  if (!formData.mediaUrl) { message.warning('请上传媒体文件'); return }
  const params = {
    title: formData.title, description: formData.description, mediaType: formData.mediaType,
    mediaUrl: formData.mediaUrl, linkUrl: formData.linkUrl, sortOrder: formData.sortOrder,
    status: formData.statusChecked ? 1 : 0
  }
  if (isEdit.value) {
    updateCarousel({ id: editId.value, ...params }, {
      onSuccess: () => { isModalVisible.value = false; loadData() },
      successMsg: '更新成功'
    })
  } else {
    createCarousel(params, {
      onSuccess: () => { isModalVisible.value = false; loadData() },
      successMsg: '创建成功'
    })
  }
}

const handleModalCancel = () => { isModalVisible.value = false }

const handleDelete = (id) => {
  deleteCarousel({ id }, { onSuccess: () => loadData(), successMsg: '删除成功' })
}

onMounted(() => { loadData() })
</script>

<style scoped>
.carousel-management { padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-section { margin-bottom: 16px; padding: 16px; background: #fff; border-radius: 8px; }
.table-section { background: #fff; border-radius: 8px; padding: 16px; }
.media-preview { position: relative; display: inline-block; }
</style>
