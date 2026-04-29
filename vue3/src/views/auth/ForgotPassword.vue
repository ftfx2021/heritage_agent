<template>
  <div v-if="!resetSuccess">
    <AuthForm
      title="找回密码"
      :fields="forgotFields"
      :form-data="forgotForm"
      :rules="rules"
      :loading="loading"
      submit-text="重置密码"
      :links="authLinks"
      @submit="handleResetPassword"
    />
  </div>

  <!-- 成功提示 -->
  <div v-else class="success-message">
    <div class="success-icon"><i class="fas fa-check"></i></div>
    <h2>密码重置成功</h2>
    <p>您的密码已成功重置，请使用新密码登录</p>
    <router-link to="/auth/login" class="login-link">立即登录</router-link>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { UserOutlined, MailOutlined, PhoneOutlined, LockOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import AuthForm from '@/components/AuthForm.vue'
import { forgetPassword } from '@/api/user'

const router = useRouter()
const loading = ref(false)
const resetSuccess = ref(false)

const forgotForm = reactive({
  username: '',
  email: '',
  phone: '',
  newPassword: '',
  confirmPassword: ''
})

// 表单字段配置
const forgotFields = [
  {
    prop: 'username',
    placeholder: '请输入用户名',
    icon: UserOutlined
  },
  {
    prop: 'email',
    placeholder: '请输入邮箱地址',
    icon: MailOutlined
  },
  {
    prop: 'phone',
    placeholder: '请输入手机号',
    icon: PhoneOutlined
  },
  {
    prop: 'newPassword',
    type: 'password',
    placeholder: '请输入新密码',
    icon: LockOutlined
  },
  {
    prop: 'confirmPassword',
    type: 'password',
    placeholder: '请确认新密码',
    icon: LockOutlined
  }
]

// 密码确认验证
const validateConfirmPassword = async (rule, value) => {
  if (value !== forgotForm.newPassword) {
    return Promise.reject('两次输入密码不一致!')
  }
  return Promise.resolve()
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度必须在3到50个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度必须在6到100个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 底部链接配置
const authLinks = [
  { text: '返回登录', to: '/auth/login' },
  { text: '还没有账号？立即注册', to: '/auth/register' }
]

// 重置密码
const handleResetPassword = async () => {
  loading.value = true
  try {
    // 调用重置密码API
    await forgetPassword({
      username: forgotForm.username,
      email: forgotForm.email,
      phone: forgotForm.phone,
      newPassword: forgotForm.newPassword
    }, {
      successMsg: '密码重置成功',
      showDefaultMsg: true
    })

    resetSuccess.value = true
  } catch (error) {
    // 错误已由request拦截器处理
    console.error('密码重置失败', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.success-message { text-align: center; padding: 40px 20px; }
.success-icon {
  width: 64px; height: 64px; margin: 0 auto 20px;
  background: #8B1A1A; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px;
}
.success-message h2 {
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 20px; color: #2C2C2C; letter-spacing: 3px; margin: 0 0 12px;
}
.success-message p { font-size: 14px; color: #999; margin: 0 0 24px; letter-spacing: 1px; }
.login-link {
  display: inline-block; padding: 10px 40px;
  background: #8B1A1A; color: #fff; text-decoration: none;
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 14px; letter-spacing: 3px; transition: background 0.2s;
}
.login-link:hover { background: #D4282D; color: #fff; }
</style>
