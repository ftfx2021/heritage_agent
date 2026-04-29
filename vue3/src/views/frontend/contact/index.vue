<template>
  <div class="contact-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">联系我们</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">联系我们</span>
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

    <div class="page-body">
      <!-- 地图 + 表单区域 -->
      <div class="contact-main">
        <!-- 左侧：地图图片占位 -->
        <div class="contact-map">
          <div class="map-placeholder">
            <i class="fas fa-map-marked-alt"></i>
            <p>地图加载中...</p>
          </div>
        </div>
        <!-- 右侧：反馈表单 -->
        <div class="contact-form-wrap">
          <h3 class="form-title">如果您有任何疑问，欢迎给我们留言</h3>
          <form class="feedback-form" @submit.prevent="handleSubmit">
            <div class="form-group">
              <input
                v-model="formData.name"
                type="text"
                class="form-input"
                placeholder="您的姓名"
                maxlength="100"
              />
            </div>
            <div class="form-group">
              <input
                v-model="formData.email"
                type="email"
                class="form-input"
                placeholder="电子邮箱"
                maxlength="200"
              />
            </div>
            <div class="form-group">
              <textarea
                v-model="formData.content"
                class="form-textarea"
                placeholder="留言内容"
                rows="5"
                maxlength="2000"
              ></textarea>
            </div>
            <div class="form-group captcha-group">
              <input
                v-model="formData.captcha"
                type="text"
                class="form-input captcha-input"
                placeholder="验证码"
                maxlength="6"
              />
              <canvas
                ref="captchaCanvas"
                width="120"
                height="40"
                class="captcha-canvas"
                @click="refreshCaptcha"
                title="点击刷新验证码"
              ></canvas>
            </div>
            <button type="submit" class="submit-btn" :disabled="submitting">
              {{ submitting ? '提交中...' : '提 交' }}
            </button>
          </form>
        </div>
      </div>

      <!-- 底部说明文字 -->
      <div class="contact-note">
        <p class="note-greeting">尊敬的朋友：</p>
        <p class="note-text">
          感谢您对中国非物质文化遗产网·中国非物质文化遗产数字博物馆的关注！也感谢您对中国非物质文化遗产保护工作的关注与支持！在我们的网站中，如果您发现有内容、文字的错误，或是技术链接等问题，或您对我们的网站和栏目还有什么样的建议、思考，请您告诉我们，以便我们将网站办得更好。
        </p>
        <p class="note-thanks">真诚致谢！</p>
        <p class="note-org">中国艺术研究院·中国非物质文化遗产保护中心</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { message } from 'ant-design-vue'
import { submitFeedback } from '@/api/FeedbackApi'
import '@/styles/scroll-header.css'

const submitting = ref(false)
const captchaCanvas = ref(null)
let captchaCode = ''

const formData = reactive({
  name: '',
  email: '',
  content: '',
  captcha: ''
})

// 前端生成验证码
const CHARS = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789'

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

function generateCode(len = 4) {
  let code = ''
  for (let i = 0; i < len; i++) {
    code += CHARS[randomInt(0, CHARS.length - 1)]
  }
  return code
}

function drawCaptcha() {
  const canvas = captchaCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const w = canvas.width
  const h = canvas.height

  // 背景
  ctx.fillStyle = '#f5f0eb'
  ctx.fillRect(0, 0, w, h)

  // 干扰线
  for (let i = 0; i < 5; i++) {
    ctx.strokeStyle = `rgba(${randomInt(150, 220)}, ${randomInt(140, 200)}, ${randomInt(130, 190)}, 0.6)`
    ctx.beginPath()
    ctx.moveTo(randomInt(0, w), randomInt(0, h))
    ctx.lineTo(randomInt(0, w), randomInt(0, h))
    ctx.stroke()
  }

  // 生成验证码文字
  captchaCode = generateCode()
  ctx.font = 'bold 26px Arial'
  ctx.textBaseline = 'middle'
  for (let i = 0; i < captchaCode.length; i++) {
    ctx.save()
    const x = 12 + i * 26
    const y = h / 2 + randomInt(-4, 4)
    const angle = (Math.random() - 0.5) * 0.4
    ctx.translate(x, y)
    ctx.rotate(angle)
    ctx.fillStyle = `rgb(${randomInt(40, 120)}, ${randomInt(30, 90)}, ${randomInt(20, 70)})`
    ctx.fillText(captchaCode[i], 0, 0)
    ctx.restore()
  }

  // 噪点
  for (let i = 0; i < 30; i++) {
    ctx.fillStyle = `rgba(${randomInt(0, 200)}, ${randomInt(0, 200)}, ${randomInt(0, 200)}, 0.5)`
    ctx.fillRect(randomInt(0, w), randomInt(0, h), 1, 1)
  }
}

const refreshCaptcha = () => {
  nextTick(() => drawCaptcha())
}

const handleSubmit = () => {
  if (!formData.name.trim()) { message.warning('请输入您的姓名'); return }
  if (!formData.email.trim()) { message.warning('请输入电子邮箱'); return }
  if (!formData.content.trim()) { message.warning('请输入留言内容'); return }
  if (!formData.captcha.trim()) { message.warning('请输入验证码'); return }

  // 前端验证码校验（忽略大小写）
  if (formData.captcha.toLowerCase() !== captchaCode.toLowerCase()) {
    message.error('验证码错误，请重新输入')
    formData.captcha = ''
    refreshCaptcha()
    return
  }

  submitting.value = true
  submitFeedback({
    name: formData.name,
    email: formData.email,
    content: formData.content
  }, {
    onSuccess: () => {
      message.success('留言提交成功，感谢您的反馈！')
      formData.name = ''
      formData.email = ''
      formData.content = ''
      formData.captcha = ''
      refreshCaptcha()
      submitting.value = false
    },
    onError: () => {
      refreshCaptcha()
      formData.captcha = ''
      submitting.value = false
    },
    showDefaultMsg: false
  })
}

onMounted(() => {
  nextTick(() => drawCaptcha())
})
</script>

<style scoped>
.contact-page { min-height: 100vh; }

.contact-main {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  gap: 0;
  border: 1px solid #e0dcd6;
  border-radius: 4px;
  overflow: hidden;
}

/* 左侧地图 */
.contact-map {
  flex: 1;
  min-height: 420px;
  background: #eee;
  position: relative;
}

.map-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
  background: #f0ece6;
}

.map-placeholder i {
  font-size: 48px;
  margin-bottom: 12px;
  color: #bbb;
}

/* 右侧表单 */
.contact-form-wrap {
  width: 420px;
  flex-shrink: 0;
  background: #a08060;
  padding: 36px 32px;
  display: flex;
  flex-direction: column;
}

.form-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 17px;
  color: #fff;
  letter-spacing: 2px;
  margin: 0 0 28px;
}

.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex: 1;
}

.form-input,
.form-textarea {
  width: 100%;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
  padding: 10px 14px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
  letter-spacing: 1px;
}

.form-input::placeholder,
.form-textarea::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.form-input:focus,
.form-textarea:focus {
  border-color: rgba(255, 255, 255, 0.5);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.captcha-group {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-input {
  flex: 1;
}

.captcha-canvas {
  height: 40px;
  width: 120px;
  cursor: pointer;
  border-radius: 2px;
  transition: opacity 0.3s;
}

.captcha-canvas:hover {
  opacity: 0.8;
}

.submit-btn {
  width: 100%;
  padding: 12px;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  font-size: 15px;
  letter-spacing: 8px;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
}

.submit-btn:hover {
  background: rgba(255, 255, 255, 0.25);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 底部说明 */
.contact-note {
  max-width: 1100px;
  margin: 40px auto 0;
  padding: 0 0 20px;
}

.note-greeting {
  font-size: 14px;
  color: #666;
  margin: 0 0 12px;
}

.note-text {
  font-size: 13px;
  color: #888;
  line-height: 2;
  text-indent: 2em;
  margin: 0 0 16px;
}

.note-thanks {
  font-size: 14px;
  color: #666;
  margin: 0 0 4px;
  text-indent: 2em;
}

.note-org {
  font-size: 13px;
  color: #888;
  text-indent: 2em;
  margin: 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .contact-main {
    flex-direction: column;
  }
  .contact-map {
    min-height: 250px;
  }
  .contact-form-wrap {
    width: 100%;
  }
}
</style>
