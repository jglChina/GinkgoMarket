<template>
  <div class="messages-page">
    <el-card shadow="never" class="chat-card" :body-style="{ padding: 0 }">
      <div class="chat-layout">
        <!-- 左：会话列表 -->
        <div class="conv-panel">
          <div class="panel-title">我的消息</div>
          <div v-if="!loadingConv && conversations.length === 0" class="empty-tip">
            暂无消息<br />可以在商品详情页点“联系卖家”发起对话
          </div>
          <div v-for="c in conversations" :key="c.userId" class="conv-item"
               :class="{ active: current && current.userId === c.userId }"
               @click="selectConversation(c)">
            <el-avatar :size="40" :src="c.avatar">{{ (c.nickname || '用')[0] }}</el-avatar>
            <div class="conv-info">
              <div class="conv-top">
                <span class="conv-name">{{ c.nickname }}</span>
                <span class="conv-time">{{ formatTime(c.lastTime) }}</span>
              </div>
              <div class="conv-bottom">
                <span class="conv-last">{{ c.lastContent }}</span>
                <el-badge v-if="c.unreadCount > 0" :value="c.unreadCount" />
              </div>
            </div>
          </div>
        </div>

        <!-- 右：聊天窗口 -->
        <div class="chat-panel">
          <template v-if="current">
            <div class="chat-header">与 {{ current.nickname }} 的对话</div>

            <div class="chat-body" ref="chatBodyRef">
              <div v-for="m in messages" :key="m.id" class="msg-row"
                   :class="{ mine: m.fromUserId === myId }">
                <div class="msg-bubble">{{ m.content }}</div>
              </div>
              <div v-if="messages.length === 0" class="empty-tip">还没有消息，打个招呼吧</div>
            </div>

            <div class="chat-input">
              <el-input v-model="inputText" type="textarea" :rows="2" resize="none"
                        maxlength="500" placeholder="输入消息，Ctrl+Enter 发送"
                        @keydown.ctrl.enter="handleSend" />
              <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
            </div>
          </template>

          <div v-else class="chat-empty">
            <el-empty description="选择左侧会话开始聊天" />
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
// 当前登录用户 id，用来判断消息是不是自己发的
const myId = computed(() => userStore.userInfo?.id)

const conversations = ref([])
const current = ref(null)
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const loadingConv = ref(false)
const chatBodyRef = ref(null)

let timer = null

// 时间显示成 MM-DD HH:mm
const formatTime = t => (t ? t.replace('T', ' ').slice(5, 16) : '')

const loadConversations = async () => {
  if (conversations.value.length === 0) loadingConv.value = true
  try {
    conversations.value = await request.get('/message/conversations')
  } finally {
    loadingConv.value = false
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatBodyRef.value) {
    chatBodyRef.value.scrollTop = chatBodyRef.value.scrollHeight
  }
}

// 加载和某人的聊天记录（后端会把对方消息标记为已读）
const loadHistory = async (scroll = true) => {
  if (!current.value) return
  messages.value = await request.get(`/message/history/${current.value.userId}`)
  if (scroll) scrollToBottom()
}

const selectConversation = async c => {
  current.value = c
  await loadHistory()
  // 打开会话后本地未读清零
  c.unreadCount = 0
  // 刷新左侧（其他会话未读数可能变化）
  loadConversations()
}

const handleSend = async () => {
  const content = inputText.value.trim()
  if (!content) {
    ElMessage.warning('请输入消息内容')
    return
  }
  if (!current.value) return

  sending.value = true
  try {
    await request.post('/message/send', {
      toUserId: current.value.userId,
      content
    })
    inputText.value = ''
    await loadHistory()
    loadConversations()
  } finally {
    sending.value = false
  }
}

// 轮询：每 5 秒刷新会话列表和当前聊天记录，模拟实时消息
const startPolling = () => {
  timer = setInterval(async () => {
    try {
      await loadConversations()
      if (current.value) {
        const before = messages.value.length
        await loadHistory(false)
        // 有新消息时滚到底部
        if (messages.value.length > before) scrollToBottom()
      }
    } catch (e) {
      // 轮询失败静默处理，不打扰用户
    }
  }, 5000)
}

onMounted(async () => {
  await loadConversations()
  startPolling()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.messages-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.chat-card {
  overflow: hidden;
}
.chat-layout {
  display: flex;
  height: 560px;
}
.conv-panel {
  width: 280px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  flex-shrink: 0;
}
.panel-title {
  padding: 12px 16px;
  font-weight: bold;
  border-bottom: 1px solid #ebeef5;
}
.conv-item {
  display: flex;
  gap: 10px;
  padding: 10px 12px;
  cursor: pointer;
  border-bottom: 1px solid #f5f5f5;
}
.conv-item {
  transition: background 0.2s ease, transform 0.2s ease;
}
.conv-item:hover {
  background: #f5fbf8;
  transform: translateX(2px);
}
.conv-item.active {
  background: linear-gradient(90deg, #e7f4ee 0%, #f7fbf8 100%);
  box-shadow: inset 3px 0 0 #F5B82E;
}
.conv-info {
  flex: 1;
  min-width: 0;
}
.conv-top {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}
.conv-time {
  color: #c0c4cc;
  font-size: 12px;
}
.conv-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
}
.conv-last {
  color: #909399;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 170px;
}
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.chat-header {
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  font-weight: bold;
}
.chat-body {
  flex: 1;
  padding: 14px;
  overflow-y: auto;
  background: #fafafa;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.msg-row {
  display: flex;
}
.msg-row.mine {
  justify-content: flex-end;
}
.msg-bubble {
  max-width: 70%;
  padding: 8px 12px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid #e6efe9;
  box-shadow: 0 2px 8px rgba(20, 83, 45, 0.06);
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
  word-break: break-word;
}
/* 自己发的消息：墨绿渐变气泡 + 阴影 */
.msg-row.mine .msg-bubble {
  background: linear-gradient(135deg, #1c6b43 0%, #14532D 100%);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(20, 83, 45, 0.25);
}
.chat-input {
  display: flex;
  gap: 10px;
  padding: 10px 12px;
  border-top: 1px solid #ebeef5;
  align-items: flex-end;
}
.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
.empty-tip {
  color: #909399;
  font-size: 13px;
  text-align: center;
  padding: 24px 12px;
  line-height: 1.7;
}
</style>
