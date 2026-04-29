<template>
  <div class="rich-text-editor">
    <Toolbar
      :editor="editorRef"
      :defaultConfig="toolbarConfig"
      :mode="mode"
      class="editor-toolbar"
    />
    <Editor
      :defaultConfig="editorConfig"
      :mode="mode"
      :modelValue="modelValue"
      class="editor-content"
      :style="{ height }"
      @onCreated="handleCreated"
      @onChange="handleChange"
    />
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { shallowRef, onBeforeUnmount, watch } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { message } from 'ant-design-vue'

const props = defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '请输入内容...' },
  height: { type: String, default: '400px' },
  disabled: { type: Boolean, default: false },
  mode: { type: String, default: 'default' },
  /** 图片上传地址 */
  uploadImageUrl: { type: String, default: '/api/file/simple/upload/image' },
  /** 视频上传地址（使用通用文件上传接口，type=VIDEO） */
  uploadVideoUrl: { type: String, default: '/api/file/simple/upload' },
  /** 图片最大大小(MB) */
  maxImageSize: { type: Number, default: 10 },
  /** 视频最大大小(MB) */
  maxVideoSize: { type: Number, default: 100 }
})

const emit = defineEmits(['update:modelValue', 'change'])

const editorRef = shallowRef(null)

// 获取token
function getToken() {
  const token = localStorage.getItem('token')
  return token ? `Bearer ${token}` : ''
}

// 工具栏配置
const toolbarConfig = {}

// 编辑器配置
const editorConfig = {
  placeholder: props.placeholder,
  readOnly: props.disabled,
  MENU_CONF: {
    uploadImage: {
      server: props.uploadImageUrl,
      fieldName: 'file',
      maxFileSize: props.maxImageSize * 1024 * 1024,
      maxNumberOfFiles: 20,
      allowedFileTypes: ['image/*'],
      headers: { Authorization: getToken() },
      customInsert(res, insertFn) {
        console.log("上传返回：",res)
        if (res.code === "200" && res.data) {
          insertFn(res.data, '', '')
        } else {
          message.error(res.message || '图片上传失败')
        }
      },
      onBeforeUpload(file) {
        return file
      },
      onError(file, err) {
        console.error('图片上传失败:', err)
        message.error('图片上传失败，请重试')
      }
    },
    uploadVideo: {
      server: props.uploadVideoUrl,
      fieldName: 'file',
      maxFileSize: props.maxVideoSize * 1024 * 1024,
      maxNumberOfFiles: 5,
      allowedFileTypes: ['video/*'],
      headers: { Authorization: getToken() },
      // 视频上传需要额外传 type 参数
      meta: { type: 'VIDEO' },
      metaWithUrl: false,
      customInsert(res, insertFn) {
        if (res.code === "200" && res.data) {
          insertFn(res.data)
        } else {
          message.error(res.message || '视频上传失败')
        }
      },
      onBeforeUpload(file) {
        return file
      },
      onError(file, err) {
        console.error('视频上传失败:', err)
        message.error('视频上传失败，请重试')
      }
    }
  }
}

// 编辑器创建完成
function handleCreated(editor) {
  editorRef.value = editor
  if (props.disabled) {
    editor.disable()
  }
}

// 内容变化
function handleChange(editor) {
  const html = editor.getHtml()
  // wangEditor 空内容时会返回 <p><br></p>
  const content = html === '<p><br></p>' ? '' : html
  emit('update:modelValue', content)
  emit('change', content)
}

// 监听禁用状态
watch(() => props.disabled, (val) => {
  if (!editorRef.value) return
  val ? editorRef.value.disable() : editorRef.value.enable()
})

// 组件销毁时销毁编辑器
onBeforeUnmount(() => {
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})
</script>

<style scoped>
.rich-text-editor {
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
  transition: border-color 0.3s;
  z-index: 100;
}

.rich-text-editor:hover {
  border-color: #40a9ff;
}

.rich-text-editor:focus-within {
  border-color: #40a9ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.editor-toolbar {
  border-bottom: 1px solid #d9d9d9;
}

.editor-content {
  overflow-y: auto;
}
</style>
