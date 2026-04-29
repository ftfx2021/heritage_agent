<template>
  <div class="auth-form">
    <div class="form-header">
      <h2 class="form-title">{{ title }}</h2>
      <div class="title-accent"></div>
    </div>

    <form @submit.prevent="handleSubmit" ref="formRef">
      <div
        v-for="field in fields"
        :key="field.prop"
        class="form-item"
        :class="{ 'has-error': errors[field.prop] }"
      >
        <div class="input-wrapper">
          <span v-if="field.icon" class="input-icon"><component :is="field.icon" /></span>
          <input
            v-model="formData[field.prop]"
            :type="field.type || 'text'"
            :placeholder="errors[field.prop] || field.placeholder"
            @keypress.enter="handleSubmit"
            @blur="validateField(field.prop)"
            @input="clearError(field.prop)"
          />
        </div>
      </div>

      <div class="form-item">
        <button type="submit" class="submit-btn" :disabled="loading">
          <span v-if="loading" class="loading-spinner"></span>
          {{ loading ? '提交中...' : submitText }}
        </button>
      </div>
    </form>

    <div class="form-links" v-if="links && links.length">
      <div v-for="link in links" :key="link.text" class="link-item">
        <router-link :to="link.to">{{ link.text }}</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  fields: { type: Array, required: true },
  formData: { type: Object, required: true },
  rules: { type: Object, required: true },
  submitText: { type: String, default: '提交' },
  loading: { type: Boolean, default: false },
  links: { type: Array, default: () => [] }
})

const emit = defineEmits(['submit'])
const formRef = ref(null)
const errors = reactive({})

const validateField = (fieldName) => {
  const fieldRules = props.rules[fieldName]
  if (!fieldRules) return true
  const value = props.formData[fieldName]
  for (const rule of fieldRules) {
    if (rule.required && (!value || value.trim() === '')) { errors[fieldName] = rule.message; return false }
    if (rule.min && value && value.length < rule.min) { errors[fieldName] = rule.message; return false }
    if (rule.max && value && value.length > rule.max) { errors[fieldName] = rule.message; return false }
    if (rule.pattern && value && !rule.pattern.test(value)) { errors[fieldName] = rule.message; return false }
    if (rule.type === 'email' && value) {
      if (!/^[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)*@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/.test(value)) { errors[fieldName] = rule.message; return false }
    }
    if (rule.validator) {
      try {
        const result = rule.validator(rule, value)
        if (result && typeof result.catch === 'function') { result.catch(err => { errors[fieldName] = err.message || err }); return true }
      } catch (error) { errors[fieldName] = error.message || error; return false }
    }
  }
  delete errors[fieldName]
  return true
}
const clearError = (fieldName) => { delete errors[fieldName] }
const validateForm = () => { let valid = true; Object.keys(props.rules).forEach(f => { if (!validateField(f)) valid = false }); return valid }
const handleSubmit = () => { if (validateForm()) emit('submit') }
defineExpose({ formRef, validateForm })
</script>

<style scoped>
.auth-form { width: 100%; }

.form-header { text-align: center; margin-bottom: 28px; }
.form-title {
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 22px; font-weight: 400; color: #2C2C2C;
  letter-spacing: 4px; margin: 0 0 12px;
}
.title-accent { width: 40px; height: 2px; background: #D4282D; margin: 0 auto; }

/* 表单项 */
.form-item { margin-bottom: 16px; }
.input-wrapper { position: relative; display: flex; align-items: center; }
.input-icon {
  position: absolute; left: 14px; color: #bbb; font-size: 14px; z-index: 1;
  display: flex; align-items: center;
}
.input-wrapper input {
  width: 100%; height: 44px; padding: 0 14px 0 40px;
  border: 1px solid #e8e0d4; background: #faf8f3;
  font-size: 14px; color: #2C2C2C; outline: none;
  letter-spacing: 1px; transition: border-color 0.2s;
}
.input-wrapper input::placeholder { color: #bbb; }
.input-wrapper input:focus { border-color: #D4282D; }
.form-item.has-error .input-wrapper input { border-color: #D4282D; }
.form-item.has-error .input-wrapper input::placeholder { color: #D4282D; }

/* 提交按钮 */
.submit-btn {
  width: 100%; height: 44px; border: none;
  background: #8B1A1A; color: #fff;
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 15px; letter-spacing: 4px; cursor: pointer;
  display: flex; align-items: center; justify-content: center; gap: 8px;
  transition: background 0.2s;
}
.submit-btn:hover:not(:disabled) { background: #D4282D; }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }

.loading-spinner {
  display: inline-block; width: 14px; height: 14px;
  border: 2px solid rgba(255,255,255,0.3); border-top-color: #fff;
  border-radius: 50%; animation: spin 0.6s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* 链接 */
.form-links { text-align: center; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0ebe3; }
.link-item { margin: 8px 0; }
.link-item a {
  color: #D4282D; text-decoration: none; font-size: 13px;
  letter-spacing: 1px; transition: color 0.2s;
}
.link-item a:hover { color: #8B1A1A; }
</style>
