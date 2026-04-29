/**
 * 非遗智能体 API 模块
 *
 * 对接 HeritageAgentController，使用 Agent 模式（SSE 流式 + 多步推理）
 */

const BASE_URL = import.meta.env.VITE_APP_BASE_API || '/api'

function getHeaders() {
  const headers = {}
  try {
    const raw = localStorage.getItem('token')
    const token = raw ? JSON.parse(raw) : null
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
  } catch {
    // token 解析失败，忽略
  }
  return headers
}

/**
 * SSE 流式对话（原生 fetch + ReadableStream）
 *
 * @param {string} message - 用户消息
 * @param {Function} onMessage - 消息回调（接收 SSE data 字符串）
 * @param {Function} onComplete - 完成回调
 * @param {Function} [onError] - 错误回调
 * @param {string} [sessionId] - 会话ID
 * @returns {AbortController}
 */
export function chatWithAgent(message, onMessage, onComplete, onError, sessionId) {
  const controller = new AbortController()

  let url = `${BASE_URL}/heritage-agent/chat?message=${encodeURIComponent(message)}`
  if (sessionId) {
    url += `&sessionId=${encodeURIComponent(sessionId)}`
  }

  const headers = getHeaders()
  headers['Accept'] = 'text/event-stream'

  fetch(url, {
    method: 'GET',
    headers,
    signal: controller.signal
  }).then(async (response) => {
    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`SSE 连接失败: ${response.status} - ${errorText}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })

      const parts = buffer.split('\n\n')
      buffer = parts.pop() || ''

      for (const part of parts) {
        if (!part.trim()) continue
        let eventData = ''
        for (const line of part.split('\n')) {
          if (line.startsWith('data:')) {
            eventData += line.substring(5)
          }
        }
        eventData = eventData.trim()
        if (eventData && typeof onMessage === 'function') {
          onMessage(eventData)
        }
      }
    }

    // 处理 buffer 中剩余数据
    if (buffer.trim()) {
      let eventData = ''
      for (const line of buffer.split('\n')) {
        if (line.startsWith('data:')) {
          eventData += line.substring(5)
        }
      }
      eventData = eventData.trim()
      if (eventData && typeof onMessage === 'function') {
        onMessage(eventData)
      }
    }

    if (typeof onComplete === 'function') onComplete()
  }).catch((error) => {
    if (error.name === 'AbortError') return
    console.error('SSE 连接错误:', error)
    if (typeof onError === 'function') onError(error)
  })

  return controller
}

/**
 * 多模态 SSE 流式对话（支持图片上传）
 *
 * @param {string} message - 用户消息
 * @param {File} imageFile - 图片文件
 * @param {Function} onMessage - 消息回调
 * @param {Function} onComplete - 完成回调
 * @param {Function} [onError] - 错误回调
 * @param {string} [sessionId] - 会话ID
 * @returns {AbortController}
 */
export function chatWithImage(message, imageFile, onMessage, onComplete, onError, sessionId) {
  const controller = new AbortController()

  const formData = new FormData()
  formData.append('message', message)
  formData.append('image', imageFile)
  if (sessionId) {
    formData.append('sessionId', sessionId)
  }

  const headers = getHeaders()
  headers['Accept'] = 'text/event-stream'
  // 不设置 Content-Type，让浏览器自动设置 multipart/form-data boundary

  fetch(`${BASE_URL}/heritage-agent/chat/multimodal`, {
    method: 'POST',
    headers,
    body: formData,
    signal: controller.signal
  }).then(async (response) => {
    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`SSE 连接失败: ${response.status} - ${errorText}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const parts = buffer.split('\n\n')
      buffer = parts.pop() || ''

      for (const part of parts) {
        if (!part.trim()) continue
        let eventData = ''
        for (const line of part.split('\n')) {
          if (line.startsWith('data:')) {
            eventData += line.substring(5)
          }
        }
        eventData = eventData.trim()
        if (eventData && typeof onMessage === 'function') {
          onMessage(eventData)
        }
      }
    }

    if (buffer.trim()) {
      let eventData = ''
      for (const line of buffer.split('\n')) {
        if (line.startsWith('data:')) {
          eventData += line.substring(5)
        }
      }
      eventData = eventData.trim()
      if (eventData && typeof onMessage === 'function') {
        onMessage(eventData)
      }
    }

    if (typeof onComplete === 'function') onComplete()
  }).catch((error) => {
    if (error.name === 'AbortError') return
    console.error('多模态 SSE 连接错误:', error)
    if (typeof onError === 'function') onError(error)
  })

  return controller
}

// ==================== 会话管理接口 ====================

async function fetchJson(url, options = {}) {
  const response = await fetch(url, {
    headers: { ...getHeaders(), 'Content-Type': 'application/json' },
    ...options
  })
  if (!response.ok) throw new Error(`请求失败: ${response.status}`)
  const result = await response.json()
  if (result.code === '200') return result.data
  throw new Error(result.msg || '请求失败')
}

export function getSessionList() {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions`)
}

export function createSession(title) {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions`, {
    method: 'POST',
    body: JSON.stringify({ title: title || '新对话' })
  })
}

export function updateSessionTitle(sessionId, title) {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions/${encodeURIComponent(sessionId)}/title`, {
    method: 'PUT',
    body: JSON.stringify({ title })
  })
}

export function deleteSession(sessionId) {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions/${encodeURIComponent(sessionId)}`, {
    method: 'DELETE'
  })
}

export function getSessionMessages(sessionId, limit = 100) {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions/${encodeURIComponent(sessionId)}/messages?limit=${limit}`)
}

export function switchSession(sessionId) {
  return fetchJson(`${BASE_URL}/heritage-agent/sessions/${encodeURIComponent(sessionId)}/switch`, {
    method: 'POST'
  })
}

export function clearMemory(sessionId) {
  return fetchJson(`${BASE_URL}/heritage-agent/memory/${encodeURIComponent(sessionId)}`, {
    method: 'DELETE'
  })
}

export function getAgentStatus() {
  return fetchJson(`${BASE_URL}/heritage-agent/status`)
}

/**
 * 文本转语音（TTS）
 *
 * @param {string} text - 要合成的文本
 * @param {string} [voice='anna'] - 音色名称
 * @returns {Promise<Blob>} MP3 音频 Blob
 */
export async function textToSpeech(text, voice = 'anna') {
  const headers = getHeaders()
  headers['Content-Type'] = 'application/json'
  const response = await fetch(`${BASE_URL}/heritage-agent/tts`, {
    method: 'POST',
    headers,
    body: JSON.stringify({ text, voice })
  })
  if (!response.ok) {
    throw new Error(`TTS 请求失败: ${response.status}`)
  }
  return await response.blob()
}
