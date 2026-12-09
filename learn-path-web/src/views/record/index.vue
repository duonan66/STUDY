<template>
  <div class="record-page">
    <el-card>
      <div slot="header" class="section-header">
        <span>学习记录</span>
      </div>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="知识掌握度" name="mastery">
          <el-table :data="masteryList" border stripe>
            <el-table-column type="index" label="#" width="60"></el-table-column>
            <el-table-column label="知识点" min-width="150">
              <template slot-scope="scope">{{ getKnowledgeName(scope.row.knowledgeId) }}</template>
            </el-table-column>
            <el-table-column prop="totalCount" label="答题次数" width="100"></el-table-column>
            <el-table-column prop="correctCount" label="正确次数" width="100"></el-table-column>
            <el-table-column label="掌握度" width="200">
              <template slot-scope="scope">
                <el-progress :percentage="scope.row.mastery" :color="getMasteryColor(scope.row.mastery)" :stroke-width="16" :text-inside="true"></el-progress>
              </template>
            </el-table-column>
            <el-table-column prop="lastStudyTime" label="最近学习" width="160"></el-table-column>
          </el-table>
          <el-empty v-if="masteryList.length === 0" description="暂无学习记录"></el-empty>
        </el-tab-pane>
        <el-tab-pane label="学习历史" name="history">
          <el-table :data="recordList" border stripe>
            <el-table-column type="index" label="#" width="60"></el-table-column>
            <el-table-column label="知识点" min-width="150">
              <template slot-scope="scope">{{ getKnowledgeName(scope.row.knowledgeId) }}</template>
            </el-table-column>
            <el-table-column label="学习时长" width="120">
              <template slot-scope="scope">{{ formatTime(scope.row.studyTime) }}</template>
            </el-table-column>
            <el-table-column label="进度" width="200">
              <template slot-scope="scope">
                <el-progress :percentage="scope.row.progress"></el-progress>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="160"></el-table-column>
          </el-table>
          <el-empty v-if="recordList.length === 0" description="暂无学习历史"></el-empty>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      activeTab: 'mastery',
      masteryList: [],
      recordList: [],
      knowledgeMap: {}
    }
  },
  computed: {
    courseId() {
      return this.$store.getters.currentCourseId
    }
  },
  watch: {
    courseId() {
      this.loadMastery()
      this.loadRecords()
    }
  },
  created() {
    this.loadKnowledge()
    this.loadMastery()
    this.loadRecords()
  },
  methods: {
    getMasteryColor(mastery) {
      if (mastery >= 80) return '#5fa88b'
      if (mastery >= 60) return '#d9a05b'
      return '#c96a6a'
    },
    getKnowledgeName(id) {
      return this.knowledgeMap[id] || id
    },
    formatTime(seconds) {
      if (!seconds) return '0秒'
      if (seconds < 60) return seconds + '秒'
      if (seconds < 3600) return Math.floor(seconds / 60) + '分钟'
      return Math.floor(seconds / 3600) + '小时' + Math.floor((seconds % 3600) / 60) + '分钟'
    },
    loadKnowledge() {
      request.get('/knowledge/front/list').then(res => {
        (res.data || []).forEach(item => {
          this.knowledgeMap[item.id] = item.name
        })
      }).catch(() => {})
    },
    loadMastery() {
      request.get('/study/my/mastery', { params: { courseId: this.courseId || undefined } }).then(res => {
        this.masteryList = res.data || []
      }).catch(() => {})
    },
    loadRecords() {
      request.get('/study/my/record', { params: { courseId: this.courseId || undefined } }).then(res => {
        this.recordList = res.data || []
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.section-header {
  font-size: 16px;
  font-weight: bold;
}
</style>
