<template>
  <div class="ai-review">
    <div class="page-header">
      <div>
        <h3>AI 内容审核</h3>
        <p class="sub">学生端 AI 助手的回答默认进入待审核，教师核对学生问题与回答后再标记通过或驳回。</p>
      </div>
      <div class="stats">
        <div class="stat-item pending">
          <span class="num">{{ stats.pending }}</span>
          <span class="label">待审核</span>
        </div>
        <div class="stat-item approved">
          <span class="num">{{ stats.approved }}</span>
          <span class="label">已通过</span>
        </div>
        <div class="stat-item rejected">
          <span class="num">{{ stats.rejected }}</span>
          <span class="label">已驳回</span>
        </div>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" size="small">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px" @change="search">
            <el-option label="待审核" :value="0"></el-option>
            <el-option label="已通过" :value="1"></el-option>
            <el-option label="已驳回" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索回答内容"
            clearable
            style="width: 220px"
            @keyup.enter.native="search"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="search">查询</el-button>
          <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-table :data="records" v-loading="loading" border stripe class="table">
      <el-table-column type="expand">
        <template slot-scope="{ row }">
          <div class="expand">
            <div class="expand-block">
              <div class="expand-label">学生问题</div>
              <div class="expand-text">{{ row.question || '（暂无）' }}</div>
            </div>
            <div class="expand-block">
              <div class="expand-label">AI 回答</div>
              <div class="expand-text answer" v-html="render(row.content)"></div>
            </div>
            <div class="expand-block" v-if="parseSources(row.sources).length">
              <div class="expand-label">引用资料</div>
              <div class="sources">
                <el-tag
                  v-for="(s, i) in parseSources(row.sources)"
                  :key="i"
                  size="mini"
                  effect="plain"
                >{{ typeLabel(s.type) }} · {{ s.title }}</el-tag>
              </div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70"></el-table-column>
      <el-table-column prop="username" label="学生" width="110"></el-table-column>
      <el-table-column prop="sessionTitle" label="会话" min-width="150" show-overflow-tooltip></el-table-column>
      <el-table-column label="AI 回答摘要" min-width="240" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span class="summary">{{ plain(row.content) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="生成方式" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.mode === 'llm' ? 'success' : 'info'" size="mini" effect="plain">
            {{ row.mode === 'llm' ? 'DeepSeek' : '本地资料' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="160"></el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusType(row.reviewStatus)" size="mini">
            {{ statusText(row.reviewStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template slot-scope="{ row }">
          <el-button
            type="success"
            size="mini"
            plain
            :disabled="row.reviewStatus === 1"
            @click="review(row, 1)"
          >通过</el-button>
          <el-button
            type="danger"
            size="mini"
            plain
            :disabled="row.reviewStatus === 2"
            @click="review(row, 2)"
          >驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next, sizes"
        :total="total"
        :current-page="query.page"
        :page-size="query.limit"
        :page-sizes="[10, 20, 50]"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      ></el-pagination>
    </div>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  name: 'AiReview',
  data() {
    return {
      loading: false,
      records: [],
      total: 0,
      stats: { pending: 0, approved: 0, rejected: 0 },
      query: {
        page: 1,
        limit: 10,
        status: 0,
        keyword: ''
      }
    }
  },
  created() {
    this.loadData()
    this.loadStats()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await request.get('/ai/tutor/review/page', { params: this.query })
        const data = res.data || {}
        this.records = data.records || []
        this.total = data.total || 0
      } catch (e) {
        this.records = []
        this.total = 0
      } finally {
        this.loading = false
      }
    },
    async loadStats() {
      const load = async status => {
        try {
          const res = await request.get('/ai/tutor/review/page', { params: { page: 1, limit: 1, status } })
          return (res.data && res.data.total) || 0
        } catch (e) {
          return 0
        }
      }
      const [pending, approved, rejected] = await Promise.all([load(0), load(1), load(2)])
      this.stats = { pending, approved, rejected }
    },
    search() {
      this.query.page = 1
      this.loadData()
    },
    reset() {
      this.query = { page: 1, limit: this.query.limit, status: 0, keyword: '' }
      this.loadData()
    },
    handlePageChange(page) {
      this.query.page = page
      this.loadData()
    },
    handleSizeChange(size) {
      this.query.limit = size
      this.query.page = 1
      this.loadData()
    },
    async review(row, status) {
      const action = status === 1 ? '通过' : '驳回'
      try {
        await this.$confirm('确定要' + action + '这条 AI 回答吗？', '提示', { type: 'warning' })
      } catch (e) {
        return
      }
      try {
        await request.post('/ai/tutor/review', { id: row.id, status })
        this.$message.success('已' + action)
        this.loadData()
        this.loadStats()
      } catch (e) {
        // 拦截器已提示
      }
    },
    statusText(status) {
      if (status === 0) return '待审核'
      if (status === 1) return '已通过'
      if (status === 2) return '已驳回'
      return '未知'
    },
    statusType(status) {
      if (status === 0) return 'warning'
      if (status === 1) return 'success'
      if (status === 2) return 'danger'
      return 'info'
    },
    typeLabel(type) {
      if (type === 'knowledge') return '知识点'
      if (type === 'course') return '课程'
      if (type === 'question') return '练习'
      return '资料'
    },
    parseSources(sources) {
      if (!sources) return []
      if (Array.isArray(sources)) return sources
      try {
        return JSON.parse(sources)
      } catch (e) {
        return []
      }
    },
    plain(text) {
      return String(text || '').replace(/[*`#]/g, '').replace(/\s+/g, ' ')
    },
    render(text) {
      if (!text) return ''
      let html = String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code>$1</code>')
      return html.replace(/\n/g, '<br>')
    }
  }
}
</script>

<style scoped>
.ai-review {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: none; }
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}
.page-header h3 {
  margin: 0 0 6px;
  font-size: 19px;
  color: #1e293b;
}
.page-header .sub {
  margin: 0;
  font-size: 13px;
  color: #94a3b8;
}
.stats {
  display: flex;
  gap: 10px;
}
.stat-item {
  min-width: 92px;
  background: #fff;
  border-radius: 10px;
  padding: 10px 16px;
  text-align: center;
  box-shadow: 0 1px 6px rgba(15, 23, 42, 0.06);
}
.stat-item .num {
  display: block;
  font-size: 20px;
  font-weight: 600;
  line-height: 1.4;
}
.stat-item .label {
  font-size: 12px;
  color: #94a3b8;
}
.stat-item.pending .num { color: #e6a23c; }
.stat-item.approved .num { color: #67c23a; }
.stat-item.rejected .num { color: #f56c6c; }
.filter-card {
  margin-bottom: 14px;
  border-radius: 10px;
}
.table {
  border-radius: 10px;
  overflow: hidden;
}
.expand {
  padding: 8px 16px 12px;
  background: #fafbfe;
}
.expand-block {
  margin-bottom: 10px;
}
.expand-label {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 4px;
}
.expand-text {
  font-size: 13px;
  color: #334155;
  line-height: 1.8;
  white-space: pre-wrap;
}
.expand-text.answer ::v-deep code {
  background: #f1f5f9;
  border-radius: 4px;
  padding: 1px 5px;
  color: #be185d;
}
.sources {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.summary {
  color: #475569;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
