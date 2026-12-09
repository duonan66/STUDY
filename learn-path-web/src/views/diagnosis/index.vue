<template>
  <div class="diagnosis-page">
    <el-card>
      <div slot="header" class="section-header">
        <span>薄弱点智能诊断</span>
        <el-button type="primary" size="small" icon="el-icon-refresh" @click="loadDiagnosis">重新诊断</el-button>
      </div>

      <div v-if="!diagnosisData" class="empty-state">
        <el-empty description="诊断中..."></el-empty>
      </div>

      <div v-else>
        <el-row :gutter="20" class="stat-row">
          <el-col :span="6">
            <div class="stat-item" style="border-left: 4px solid #409EFF">
              <p class="stat-value">{{ diagnosisData.totalKnowledge }}</p>
              <p class="stat-label">总知识点</p>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" style="border-left: 4px solid #67C23A">
              <p class="stat-value">{{ diagnosisData.masteredCount }}</p>
              <p class="stat-label">已掌握</p>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" style="border-left: 4px solid #E6A23C">
              <p class="stat-value">{{ diagnosisData.learningCount }}</p>
              <p class="stat-label">学习中</p>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" style="border-left: 4px solid #F56C6C">
              <p class="stat-value">{{ diagnosisData.weakCount }}</p>
              <p class="stat-label">薄弱点</p>
            </div>
          </el-col>
        </el-row>

        <div v-if="diagnosisData.weakPoints && diagnosisData.weakPoints.length > 0">
          <h3 style="margin: 20px 0 15px; color: #333">薄弱知识点分析</h3>
          <el-collapse>
            <el-collapse-item v-for="(item, index) in diagnosisData.weakPoints" :key="index">
              <template slot="title">
                <div class="weak-header">
                  <span class="weak-name">{{ item.knowledge.name }}</span>
                  <el-progress
                    :percentage="item.mastery"
                    :color="'#F56C6C'"
                    :stroke-width="14"
                    :text-inside="true"
                    style="width: 150px; margin-left: 15px"
                  ></el-progress>
                  <span class="weak-stat">{{ item.correctCount }}/{{ item.totalCount }} 正确</span>
                </div>
              </template>
              <div class="weak-detail">
                <div v-if="item.preKnowledge && item.preKnowledge.length > 0">
                  <p class="pre-title">前置知识点掌握情况：</p>
                  <div v-for="(pre, pi) in item.preKnowledge" :key="pi" class="pre-item">
                    <span class="pre-name">{{ pre.knowledge.name }}</span>
                    <el-progress
                      :percentage="pre.mastery"
                      :color="pre.isWeak ? '#F56C6C' : '#67C23A'"
                      :stroke-width="12"
                      :text-inside="true"
                      style="width: 120px; margin-left: 10px"
                    ></el-progress>
                    <el-tag v-if="pre.isWeak" size="mini" type="danger" style="margin-left: 8px">根本薄弱点</el-tag>
                  </div>
                </div>
                <div class="suggestion">
                  <p>建议：先巩固前置知识点的学习，再回过头攻克该知识点。</p>
                  <el-button type="text" @click="goStudy(item.knowledge)">去学习 ></el-button>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
        <el-empty v-else description="没有发现薄弱知识点，继续保持！"></el-empty>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      diagnosisData: null
    }
  },
  computed: {
    courseId() {
      return this.$store.getters.currentCourseId
    },
    courseName() {
      const course = this.$store.getters.currentCourse
      return course ? course.title : ''
    }
  },
  watch: {
    courseId() {
      this.loadDiagnosis()
    }
  },
  created() {
    this.loadDiagnosis()
  },
  methods: {
    loadDiagnosis() {
      this.diagnosisData = null
      if (!this.courseId) {
        this.diagnosisData = { totalKnowledge: 0, masteredCount: 0, learningCount: 0, weakCount: 0, notStartedCount: 0, weakPoints: [] }
        return
      }
      request.get('/study/my/diagnosis', { params: { courseId: this.courseId } }).then(res => {
        this.diagnosisData = res.data
      }).catch(() => {
        this.diagnosisData = { totalKnowledge: 0, masteredCount: 0, learningCount: 0, weakCount: 0, notStartedCount: 0, weakPoints: [] }
      })
    },
    goStudy(knowledge) {
      this.$router.push({
        path: '/study',
        query: { knowledgeId: knowledge.id, courseId: this.courseId, name: knowledge.name }
      }).catch(() => {})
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
  margin-bottom: 10px;
}
.stat-item {
  background: #fafafa;
  padding: 15px 20px;
  border-radius: 4px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 5px;
}
.weak-header {
  display: flex;
  align-items: center;
  width: 100%;
}
.weak-name {
  font-weight: bold;
  min-width: 120px;
}
.weak-stat {
  margin-left: 15px;
  color: #999;
  font-size: 13px;
}
.weak-detail {
  padding: 10px 0;
}
.pre-title {
  color: #666;
  font-size: 13px;
  margin-bottom: 10px;
}
.pre-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.pre-name {
  min-width: 100px;
  font-size: 13px;
}
.suggestion {
  margin-top: 15px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
}
</style>
