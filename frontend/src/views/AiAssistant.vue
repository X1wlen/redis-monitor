<template>
  <div class="ai-page">
    <el-card shadow="never" class="chat-card">
      <template #header>
        <div class="chat-header">
          <span>智能运维客服</span>
          <el-tag :type="isOnline ? 'success' : 'info'" size="small">
            {{ isOnline ? '在线' : '离线' }}
          </el-tag>
        </div>
      </template>

      <div class="chat-messages" ref="messagesRef">
        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message"
          :class="msg.role"
        >
          <el-avatar :size="36" :class="msg.role">
            {{ msg.role === 'user' ? '我' : 'AI' }}
          </el-avatar>
          <div class="bubble">{{ msg.content }}</div>
        </div>
        <div v-if="isLoading" class="message assistant">
          <el-avatar :size="36">AI</el-avatar>
          <div class="bubble loading">思考中...</div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="输入运维问题，例如：如何排查慢 SQL？"
          @keyup.enter.exact="sendMessage"
        />
        <el-button type="primary" :loading="isLoading" :disabled="!inputMessage.trim()" @click="sendMessage">
          发送
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { chat, checkHealth } from '@/api/ai'

const messages = ref([
  { role: 'assistant', content: '您好！我是智能运维助手，可帮您分析慢接口、QPS 告警与系统优化问题。' }
])
const inputMessage = ref('')
const isLoading = ref(false)
const isOnline = ref(false)
const messagesRef = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const sendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || isLoading.value) return

  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''
  isLoading.value = true
  await scrollToBottom()

  try {
    const history = messages.value.slice(0, -1).map((m) => ({
      role: m.role,
      content: m.content
    }))
    const res = await chat({ message: text, history })
    messages.value.push({ role: 'assistant', content: res.data })
  } catch {
    messages.value.push({ role: 'assistant', content: '抱歉，我暂时无法回答，请稍后重试。' })
  } finally {
    isLoading.value = false
    await scrollToBottom()
  }
}

onMounted(async () => {
  try {
    await checkHealth()
    isOnline.value = true
  } catch {
    isOnline.value = false
  }
})
</script>

<style scoped>
.ai-page {
  max-width: 900px;
}

.chat-card {
  min-height: 600px;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chat-messages {
  height: 420px;
  overflow-y: auto;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.message.user .bubble {
  background: #409eff;
  color: #fff;
}

.message.assistant .bubble {
  background: #fff;
  border: 1px solid #ebeef5;
}

.bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.bubble.loading {
  color: #909399;
}

.chat-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input .el-button {
  height: 52px;
}
</style>
