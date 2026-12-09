<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header">知识点资源分布</div>
          <div ref="knowledgeChart" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">学生掌握度分布</div>
          <div ref="studentChart" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <div slot="header">知识点掌握统计</div>
          <el-table :data="knowledgeStats" border stripe max-height="400">
            <el-table-column prop="name" label="知识点" min-width="150"></el-table-column>
            <el-table-column prop="courseCount" label="课程数" width="80"></el-table-column>
            <el-table-column prop="questionCount" label="试题数" width="80"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">学生学习统计</div>
          <el-table :data="studentStats" border stripe max-height="400">
            <el-table-column prop="username" label="用户名" min-width="100"></el-table-column>
            <el-table-column prop="realName" label="姓名" min-width="100"></el-table-column>
            <el-table-column prop="knowledgeCount" label="学习知识点" width="100"></el-table-column>
            <el-table-column label="平均掌握度" width="120">
              <template slot-scope="scope">
                <el-progress :percentage="scope.row.avgMastery" :color="getMasteryColor(scope.row.avgMastery)" :stroke-width="14" :text-inside="true"></el-progress>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import request from '../../utils/request'
import * as echarts from 'echarts'

export default {
  data() {
    return {
      knowledgeStats: [],
      studentStats: [],
      knowledgeChartInstance: null,
      studentChartInstance: null
    }
  },
  created() {
    this.loadKnowledgeStats()
    this.loadStudentStats()
  },
  beforeDestroy() {
    if (this.knowledgeChartInstance) this.knowledgeChartInstance.dispose()
    if (this.studentChartInstance) this.studentChartInstance.dispose()
  },
  methods: {
    getMasteryColor(mastery) {
      if (mastery >= 80) return '#67C23A'
      if (mastery >= 60) return '#E6A23C'
      return '#F56C6C'
    },
    loadKnowledgeStats() {
      request.get('/statistic/knowledge').then(res => {
        this.knowledgeStats = res.data || []
        this.$nextTick(() => this.renderKnowledgeChart())
      }).catch(() => {})
    },
    loadStudentStats() {
      request.get('/statistic/student').then(res => {
        this.studentStats = res.data || []
        this.$nextTick(() => this.renderStudentChart())
      }).catch(() => {})
    },
    renderKnowledgeChart() {
      if (!this.$refs.knowledgeChart) return
      if (!this.knowledgeChartInstance) {
        this.knowledgeChartInstance = echarts.init(this.$refs.knowledgeChart)
      }
      const names = this.knowledgeStats.map(item => item.name)
      const courseCounts = this.knowledgeStats.map(item => item.courseCount)
      const questionCounts = this.knowledgeStats.map(item => item.questionCount)
      this.knowledgeChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['课程数', '试题数'] },
        grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: names,
          axisLabel: { rotate: 30, interval: 0 }
        },
        yAxis: { type: 'value' },
        series: [
          { name: '课程数', type: 'bar', data: courseCounts, itemStyle: { color: '#409EFF' } },
          { name: '试题数', type: 'bar', data: questionCounts, itemStyle: { color: '#E6A23C' } }
        ]
      })
    },
    renderStudentChart() {
      if (!this.$refs.studentChart) return
      if (!this.studentChartInstance) {
        this.studentChartInstance = echarts.init(this.$refs.studentChart)
      }
      const names = this.studentStats.map(item => item.realName || item.username)
      const masteryValues = this.studentStats.map(item => item.avgMastery)
      const colors = masteryValues.map(v => {
        if (v >= 80) return '#67C23A'
        if (v >= 60) return '#E6A23C'
        return '#F56C6C'
      })
      this.studentChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: names,
          axisLabel: { rotate: 30, interval: 0 }
        },
        yAxis: { type: 'value', max: 100, name: '掌握度(%)' },
        series: [{
          name: '平均掌握度',
          type: 'bar',
          data: masteryValues.map((v, i) => ({ value: v, itemStyle: { color: colors[i] } })),
          markLine: {
            data: [
              { yAxis: 60, label: { formatter: '及格线' }, lineStyle: { color: '#E6A23C', type: 'dashed' } },
              { yAxis: 80, label: { formatter: '优秀线' }, lineStyle: { color: '#67C23A', type: 'dashed' } }
            ]
          }
        }]
      })
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 10px 0;
}
</style>
