<template>
  <div class="course-analytics">
    <el-card>
      <div slot="header" class="section-header">
        <span>课程教学看板</span>
        <el-select v-model="courseId" filterable placeholder="选择课程" style="width: 240px" @change="loadData">
          <el-option v-for="c in courses" :key="c.id" :label="c.title" :value="c.id"></el-option>
        </el-select>
      </div>

      <div v-if="!data" class="empty-state">
        <el-empty description="请选择课程查看教学数据"></el-empty>
      </div>
      <div v-else>
        <el-row :gutter="16" class="stat-row">
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ data.studentCount }}</div>
              <div class="stat-label">参与学生数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ data.participationRate }}%</div>
              <div class="stat-label">参与率（共 {{ data.totalStudents }} 人）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ data.avgProgress }}%</div>
              <div class="stat-label">平均学习进度</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ data.answerCount }}</div>
              <div class="stat-label">答题总数</div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-card shadow="never" class="sub-card">
              <div slot="header">掌握度分布</div>
              <div v-for="item in masteryRows" :key="item.label" class="dist-row">
                <span class="dist-label">{{ item.label }}</span>
                <el-progress :percentage="item.percent" :color="item.color" :stroke-width="12"></el-progress>
                <span class="dist-count">{{ item.count }} 个知识点</span>
              </div>
              <el-empty v-if="masteryRows.length === 0" description="暂无掌握度数据" :image-size="60"></el-empty>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="never" class="sub-card">
              <div slot="header">题目难度与正确率</div>
              <el-table :data="difficultyRows" size="small">
                <el-table-column prop="label" label="难度" width="100"></el-table-column>
                <el-table-column prop="questionCount" label="题目数" width="90"></el-table-column>
                <el-table-column prop="answerCount" label="作答数" width="90"></el-table-column>
                <el-table-column label="正确率">
                  <template slot-scope="scope">{{ scope.row.correctRate }}%</template>
                </el-table-column>
              </el-table>
              <div class="trend-title">近 7 天答题趋势</div>
              <div class="trend-list">
                <span v-for="t in data.studyTrend" :key="t.date" class="trend-item">
                  {{ t.date }}：{{ t.count }}
                </span>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      courses: [],
      courseId: null,
      data: null
    }
  },
  computed: {
    masteryRows() {
      if (!this.data || !this.data.masteryDistribution) return []
      const dist = this.data.masteryDistribution
      const total = (dist.low || 0) + (dist.mid || 0) + (dist.high || 0)
      if (!total) return []
      return [
        { label: '未掌握（<60%）', count: dist.low, percent: Math.round((dist.low * 100) / total), color: '#c96a6a' },
        { label: '基本掌握（60-80%）', count: dist.mid, percent: Math.round((dist.mid * 100) / total), color: '#d9a05b' },
        { label: '熟练掌握（>=80%）', count: dist.high, percent: Math.round((dist.high * 100) / total), color: '#5fa88b' }
      ]
    },
    difficultyRows() {
      if (!this.data || !this.data.difficultyStats) return []
      const names = { 1: '简单', 2: '中等', 3: '困难' }
      return Object.keys(this.data.difficultyStats).map(key => ({
        label: names[key] || key,
        questionCount: this.data.difficultyStats[key].questionCount,
        answerCount: this.data.difficultyStats[key].answerCount,
        correctRate: this.data.difficultyStats[key].correctRate
      }))
    }
  },
  created() {
    this.loadCourses()
  },
  methods: {
    loadCourses() {
      request.get('/course/front/list').then(res => {
        this.courses = res.data || []
        if (this.courses.length) {
          this.courseId = this.courses[0].id
          this.loadData()
        }
      }).catch(() => {})
    },
    loadData() {
      if (!this.courseId) return
      request.get('/teacher/classes/' + this.courseId + '/analytics').then(res => {
        this.data = res.data
      }).catch(() => {
        this.data = null
      })
    }
  }
}
</script>

<style scoped>
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  background: #f7f9fa;
  border: 1px solid #e2e8ec;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: #4a7c9e;
}
.stat-label {
  font-size: 13px;
  color: #6b7b84;
  margin-top: 4px;
}
.sub-card {
  margin-bottom: 16px;
}
.dist-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.dist-label {
  width: 140px;
  font-size: 13px;
  color: #2f3a40;
}
.dist-row .el-progress {
  flex: 1;
}
.dist-count {
  width: 80px;
  font-size: 12px;
  color: #6b7b84;
  text-align: right;
}
.trend-title {
  margin: 14px 0 8px;
  font-size: 13px;
  color: #6b7b84;
}
.trend-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.trend-item {
  font-size: 12px;
  color: #4a7c9e;
  background: #eaf2f6;
  padding: 2px 8px;
  border-radius: 10px;
}
.empty-state {
  padding: 30px 0;
}
</style>
