<template>
  <div class="ai-tutor">
    <div class="page-head">
      <div class="head-left">
        <h2>AI 学习助手</h2>
        <p class="sub">基于课程知识库回答你的问题，结合知识点与掌握度给出学习建议，AI 生成内容仅供参考。</p>
      </div>
      <el-tag :type="status.available ? 'success' : 'warning'" effect="plain" size="small" class="status-tag">
        <i :class="status.available ? 'el-icon-cpu' : 'el-icon-connection'"></i>
        {{ status.available ? 'DeepSeek · ' + status.model : '本地资料模式' }}
      </el-tag>
    </div>

    <div class="chat-shell">
      <aside class="session-panel">
        <div class="session-head">
          <el-button type="primary" size="small" icon="el-icon-plus" @click="newSession">新建对话</el-button>
        </div>
        <div class="session-list">
          <div
            v-for="s in sessions"
            :key="s.id"
            class="session-item"
            :class="{ active: s.id === sessionId }"
            @click="openSession(s)"
          >
            <div class="session-title">{{ s.title || '未命名对话' }}</div>
            <div class="session-meta">{{ formatTime(s.updateTime) }} · {{ s.messageCount }} 条消息</div>
            <i class="el-icon-delete session-del" title="删除会话" @click.stop="removeSession(s)"></i>
          </div>
          <div v-if="!sessions.length" class="empty-sessions">
            <i class="el-icon-chat-line-square"></i>
            <p>还没有对话记录</p>
          </div>
        </div>
      </aside>

      <section class="chat-panel">
        <div class="chat-toolbar">
          <span class="toolbar-label"><i class="el-icon-paperclip"></i> 关联知识点</span>
          <el-select
            v-model="knowledgeId"
            size="small"
            clearable
            filterable
            placeholder="自动按问题匹配"
            style="width: 220px"
            @change="onKnowledgeChange"
          >
            <el-option v-for="k in knowledgeList" :key="k.id" :label="k.name" :value="k.id"></el-option>
          </el-select>
          <span class="toolbar-tip">回答会引用该知识点的课程资料与你的掌握度</span>
        </div>

        <div ref="msgBox" class="message-box">
          <div v-if="!messages.length && !sending" class="welcome">
            <div class="welcome-icon"><i class="el-icon-magic-stick"></i></div>
            <h3>你好，我是课程学习助手</h3>
            <p>可以问我知识点概念、错题原因或学习方法，我会优先依据课程资料回答。</p>
            <div class="prompt-list">
              <div v-for="(p, idx) in status.prompts" :key="idx" class="prompt-chip" @click="ask(p)">
                <i class="el-icon-chat-dot-round"></i> {{ p }}
              </div>
            </div>
          </div>

          <div v-for="(m, idx) in messages" :key="idx" class="msg-row" :class="m.role">
            <div class="avatar" :class="m.role">
              <i :class="m.role === 'user' ? 'el-icon-user-solid' : 'el-icon-magic-stick'"></i>
            </div>
            <div class="bubble-wrap">
              <div class="bubble">
                <div v-if="m.role === 'assistant'" class="md" v-html="render(m.content)"></div>
                <div v-else class="plain">{{ m.content }}</div>
              </div>
              <div v-if="m.role === 'assistant'" class="msg-foot">
                <template v-if="m.sources && m.sources.length">
                  <el-tag
                    v-for="(src, i) in m.sources"
                    :key="i"
                    size="mini"
                    effect="plain"
                    class="src-tag"
                  >{{ typeLabel(src.type) }} · {{ src.title }}</el-tag>
                </template>
                <span class="disclaimer">{{ footText(m) }}</span>
              </div>
            </div>
          </div>

          <div v-if="sending" class="msg-row assistant">
            <div class="avatar assistant"><i class="el-icon-magic-stick"></i></div>
            <div class="bubble typing">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div class="composer">
          <el-input
            v-model="input"
            type="textarea"
            :rows="2"
            resize="none"
            maxlength="500"
            show-word-limit
            placeholder="输入你的问题，Enter 发送，Shift + Enter 换行"
            @keydown.native="onKeydown"
          ></el-input>
          <el-button type="primary" :loading="sending" icon="el-icon-s-promotion" @click="send">发送</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  name: 'AiTutor',
  data() {
    return {
      status: { available: false, model: '', prompts: [] },
      knowledgeList: [],
      knowledgeId: null,
      sessions: [],
      sessionId: null,
      messages: [],
      input: '',
      sending: false
    }
  },
  created() {
    const kid = this.$route.query.knowledgeId
    if (kid) {
      this.knowledgeId = Number(kid)
    }
    this.loadStatus()
    this.loadKnowledge()
    this.loadSessions()
  },
  methods: {
    async loadStatus() {
      try {
        const res = await request.get('/ai/tutor/status')
        this.status = res.data || this.status
      } catch (e) {
        // 未登录时由拦截器跳转登录页
      }
    },
    async loadKnowledge() {
      try {
        const courseId = this.$store.getters.currentCourseId
        if (courseId) {
          const res = await request.get('/course/' + courseId + '/knowledge-points')
          this.knowledgeList = (res.data || []).map(k => ({
            id: k.knowledgeId,
            name: k.name
          }))
        } else {
          const res = await request.get('/knowledge/front/list')
          this.knowledgeList = res.data || []
        }
      } catch (e) {
        this.knowledgeList = []
      }
    },
    async loadSessions() {
      try {
        const res = await request.get('/ai/tutor/sessions', {
          params: { courseId: this.$store.getters.currentCourseId || undefined }
        })
        this.sessions = res.data || []
      } catch (e) {
        this.sessions = []
      }
    },
    newSession() {
      this.sessionId = null
      this.messages = []
      this.input = ''
    },
    async openSession(session) {
      if (this.sending) return
      this.sessionId = session.id
      this.knowledgeId = session.knowledgeId || null
      try {
        const res = await request.get('/ai/tutor/sessions/' + session.id + '/messages')
        this.messages = (res.data || []).map(m => this.normalizeMessage(m))
        this.scrollToBottom()
      } catch (e) {
        this.messages = []
      }
    },
    async removeSession(session) {
      try {
        await this.$confirm('删除后无法恢复，确定删除该对话吗？', '提示', { type: 'warning' })
      } catch (e) {
        return
      }
      try {
        await request.delete('/ai/tutor/sessions/' + session.id)
        if (this.sessionId === session.id) {
          this.newSession()
        }
        this.loadSessions()
        this.$message.success('已删除')
      } catch (e) {
        // 拦截器已提示
      }
    },
    onKnowledgeChange() {
      // 切换知识点只影响后续提问；已有会话保持原上下文
    },
    onKeydown(event) {
      if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault()
        this.send()
      }
    },
    ask(text) {
      this.input = text
      this.send()
    },
    async send() {
      const content = (this.input || '').trim()
      if (!content || this.sending) return
      this.sending = true
      this.messages.push({ role: 'user', content: content, sources: [] })
      this.input = ''
      this.scrollToBottom()
      try {
        const body = {
          sessionId: this.sessionId,
          courseId: this.$store.getters.currentCourseId,
          knowledgeId: this.knowledgeId,
          content: content
        }
        const res = await request.post('/ai/tutor/chat', body, { timeout: 90000 })
        const data = res.data || {}
        this.sessionId = data.sessionId
        this.messages.push(this.normalizeMessage({
          role: 'assistant',
          content: data.content,
          sources: data.sources,
          mode: data.mode,
          model: data.model
        }))
        this.loadSessions()
      } catch (e) {
        this.messages.push({
          role: 'assistant',
          content: '抱歉，这次回答没有成功，请稍后再试。',
          sources: [],
          mode: 'error'
        })
      } finally {
        this.sending = false
        this.scrollToBottom()
      }
    },
    normalizeMessage(m) {
      let sources = m.sources
      if (typeof sources === 'string') {
        try {
          sources = JSON.parse(sources)
        } catch (e) {
          sources = []
        }
      }
      return {
        role: m.role,
        content: m.content || '',
        sources: sources || [],
        mode: m.mode,
        model: m.model
      }
    },
    render(text) {
      if (!text) return ''
      let html = String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code>$1</code>')
      html = html.replace(/\n/g, '<br>')
      return html
    },
    typeLabel(type) {
      if (type === 'knowledge') return '知识点'
      if (type === 'course') return '课程'
      if (type === 'question') return '练习'
      return '资料'
    },
    footText(m) {
      if (m.mode === 'local') return 'AI 服务未连接，以上由本地课程资料整理，仅供参考'
      if (m.mode === 'error') return ''
      return '内容由 AI 生成，仅供参考，请结合课程资料核验'
    },
    formatTime(time) {
      if (!time) return ''
      const text = String(time).replace('T', ' ')
      return text.length >= 16 ? text.substring(5, 16) : text
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const box = this.$refs.msgBox
        if (box) {
          box.scrollTop = box.scrollHeight
        }
      })
    }
  }
}
</script>

<style scoped>
.ai-tutor {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: none; }
}
.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}
.page-head h2 {
  margin: 0 0 6px;
  font-size: 22px;
  color: #1e293b;
}
.page-head .sub {
  margin: 0;
  font-size: 13px;
  color: #94a3b8;
}
.status-tag i {
  margin-right: 4px;
}
.chat-shell {
  display: flex;
  gap: 16px;
  height: calc(100vh - 250px);
  min-height: 560px;
}
.session-panel {
  width: 240px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.06);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.session-head {
  padding: 14px;
  border-bottom: 1px solid #f1f5f9;
}
.session-head .el-button {
  width: 100%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
}
.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}
.session-item {
  position: relative;
  padding: 10px 26px 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 4px;
}
.session-item:hover {
  background: #f8fafc;
}
.session-item.active {
  background: rgba(99, 102, 241, 0.08);
}
.session-title {
  font-size: 13px;
  color: #334155;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.session-item.active .session-title {
  color: #6366f1;
}
.session-meta {
  margin-top: 4px;
  font-size: 11px;
  color: #94a3b8;
}
.session-del {
  position: absolute;
  right: 8px;
  top: 12px;
  color: #cbd5e1;
  font-size: 13px;
  display: none;
}
.session-item:hover .session-del {
  display: block;
}
.session-del:hover {
  color: #ef4444;
}
.empty-sessions {
  text-align: center;
  color: #cbd5e1;
  padding: 40px 10px;
  font-size: 13px;
}
.empty-sessions i {
  font-size: 30px;
  display: block;
  margin-bottom: 8px;
}
.chat-panel {
  flex: 1;
  min-width: 0;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.06);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-bottom: 1px solid #f1f5f9;
  background: #fcfdff;
}
.toolbar-label {
  font-size: 13px;
  color: #64748b;
}
.toolbar-label i {
  color: #8b5cf6;
}
.toolbar-tip {
  font-size: 12px;
  color: #cbd5e1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.message-box {
  flex: 1;
  overflow-y: auto;
  padding: 18px 20px;
  background: #f8fafc;
}
.welcome {
  text-align: center;
  padding: 40px 20px;
}
.welcome-icon {
  width: 54px;
  height: 54px;
  border-radius: 16px;
  margin: 0 auto 14px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
}
.welcome-icon i {
  color: #fff;
  font-size: 26px;
}
.welcome h3 {
  margin: 0 0 8px;
  color: #1e293b;
  font-size: 17px;
}
.welcome p {
  margin: 0 auto 20px;
  max-width: 440px;
  font-size: 13px;
  color: #94a3b8;
  line-height: 1.7;
}
.prompt-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 420px;
  margin: 0 auto;
}
.prompt-chip {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 10px 14px;
  font-size: 13px;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
}
.prompt-chip:hover {
  border-color: #a5b4fc;
  color: #6366f1;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.12);
}
.msg-row {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.msg-row.user {
  flex-direction: row-reverse;
}
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}
.avatar.assistant {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
}
.avatar.user {
  background: #e2e8f0;
  color: #475569;
}
.bubble-wrap {
  max-width: 76%;
}
.msg-row.user .bubble-wrap {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}
.bubble {
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  line-height: 1.75;
  color: #334155;
  word-break: break-word;
}
.msg-row.user .bubble {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  border-top-right-radius: 2px;
}
.msg-row.assistant .bubble {
  background: #fff;
  border: 1px solid #eef2f7;
  border-top-left-radius: 2px;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.04);
}
.bubble .plain {
  white-space: pre-wrap;
}
.md strong {
  color: #4338ca;
}
.md code {
  background: #f1f5f9;
  border-radius: 4px;
  padding: 1px 5px;
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
  color: #be185d;
}
.md br {
  content: '';
}
.msg-foot {
  margin-top: 6px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
}
.src-tag {
  background: #f5f3ff;
  border-color: #ddd6fe;
  color: #7c3aed;
}
.disclaimer {
  font-size: 11px;
  color: #b6c2d1;
}
.typing {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 16px 18px;
}
.typing span {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #a5b4fc;
  animation: blink 1.2s infinite;
}
.typing span:nth-child(2) { animation-delay: 0.2s; }
.typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes blink {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}
.composer {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  padding: 12px 16px;
  border-top: 1px solid #f1f5f9;
  background: #fff;
}
.composer .el-textarea {
  flex: 1;
}
.composer .el-button {
  height: 54px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
}
</style>
