<template>
  <div class="dashboard">
    <div class="stat-row">
      <el-card shadow="hover" class="stat-card" v-for="item in statCards" :key="item.label">
        <div class="stat-content">
          <div class="stat-info">
            <p class="stat-label">{{ item.label }}</p>
            <p class="stat-value">{{ item.value }}</p>
          </div>
          <i :class="item.icon" class="stat-icon" :style="{ color: item.color }"></i>
        </div>
      </el-card>
    </div>
    <div class="chart-row">
      <el-card shadow="hover" class="chart-card">
        <div slot="header" class="chart-header">知识点分类分布</div>
        <div ref="categoryChart" class="chart-container"></div>
      </el-card>
      <el-card shadow="hover" class="chart-card">
        <div slot="header" class="chart-header">试题类型分布</div>
        <div ref="questionChart" class="chart-container"></div>
      </el-card>
    </div>
    <div class="chart-row">
      <el-card shadow="hover" class="chart-card">
        <div slot="header" class="chart-header">知识点难度分布</div>
        <div ref="difficultyChart" class="chart-container"></div>
      </el-card>
      <el-card shadow="hover" class="chart-card">
        <div slot="header" class="chart-header">近7天学习趋势</div>
        <div ref="trendChart" class="chart-container"></div>
      </el-card>
    </div>
  </div>
</template>

<script>
import request from '../../utils/request'
import * as echarts from 'echarts'

export default {
  data() {
    return {
      statCards: [
        { label: '学生数量', value: 0, icon: 'el-icon-user', color: '#409EFF' },
        { label: '教师数量', value: 0, icon: 'el-icon-s-custom', color: '#67C23A' },
        { label: '知识点数', value: 0, icon: 'el-icon-connection', color: '#E6A23C' },
        { label: '课程数量', value: 0, icon: 'el-icon-reading', color: '#F56C6C' },
        { label: '试题数量', value: 0, icon: 'el-icon-edit-outline', color: '#909399' }
      ],
      categoryChartInstance: null,
      questionChartInstance: null,
      difficultyChartInstance: null,
      trendChartInstance: null
    }
  },
  created() {
    this.loadData()
  },
  mounted() {
    this.$nextTick(() => {
      this.initCharts()
    })
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.categoryChartInstance) this.categoryChartInstance.dispose()
    if (this.questionChartInstance) this.questionChartInstance.dispose()
    if (this.difficultyChartInstance) this.difficultyChartInstance.dispose()
    if (this.trendChartInstance) this.trendChartInstance.dispose()
  },
  methods: {
    handleResize() {
      if (this.categoryChartInstance) this.categoryChartInstance.resize()
      if (this.questionChartInstance) this.questionChartInstance.resize()
      if (this.difficultyChartInstance) this.difficultyChartInstance.resize()
      if (this.trendChartInstance) this.trendChartInstance.resize()
    },
    loadData() {
      request.get('/statistic/dashboard').then(res => {
        this.statCards[0].value = res.data.userCount
        this.statCards[1].value = res.data.teacherCount
        this.statCards[2].value = res.data.knowledgeCount
        this.statCards[3].value = res.data.courseCount
        this.statCards[4].value = res.data.questionCount
      }).catch(() => {})
    },
    initCharts() {
      this.initCategoryChart()
      this.initQuestionChart()
      this.initDifficultyChart()
      this.initTrendChart()
    },
    initCategoryChart() {
      this.categoryChartInstance = echarts.init(this.$refs.categoryChart)
      request.get('/statistic/chart/category').then(res => {
        this.categoryChartInstance.setOption({
          tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
          legend: { bottom: 10, left: 'center' },
          color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272'],
          series: [{
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['50%', '45%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
            label: { show: false },
            emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
            data: res.data
          }]
        })
      })
    },
    initQuestionChart() {
      this.questionChartInstance = echarts.init(this.$refs.questionChart)
      request.get('/statistic/chart/question-type').then(res => {
        this.questionChartInstance.setOption({
          tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
          legend: { bottom: 10, left: 'center' },
          color: ['#409EFF', '#67C23A', '#E6A23C'],
          series: [{
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['50%', '45%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
            label: { show: false },
            emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
            data: res.data
          }]
        })
      })
    },
    initDifficultyChart() {
      this.difficultyChartInstance = echarts.init(this.$refs.difficultyChart)
      request.get('/statistic/chart/difficulty').then(res => {
        const names = res.data.map(item => item.name)
        const values = res.data.map(item => item.value)
        this.difficultyChartInstance.setOption({
          tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: names, axisLabel: { interval: 0 } },
          yAxis: { type: 'value', minInterval: 1 },
          series: [{
            type: 'bar',
            data: values,
            itemStyle: {
              borderRadius: [4, 4, 0, 0],
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#83bff6' },
                { offset: 1, color: '#188df0' }
              ])
            },
            barWidth: '50%'
          }]
        })
      })
    },
    initTrendChart() {
      this.trendChartInstance = echarts.init(this.$refs.trendChart)
      request.get('/statistic/chart/study-trend').then(res => {
        this.trendChartInstance.setOption({
          tooltip: { trigger: 'axis' },
          legend: { data: ['学习记录', '答题记录'], bottom: 10 },
          grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
          xAxis: { type: 'category', boundaryGap: false, data: res.data.dates },
          yAxis: { type: 'value', minInterval: 1 },
          series: [
            { name: '学习记录', type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: res.data.studyCounts, itemStyle: { color: '#409EFF' } },
            { name: '答题记录', type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: res.data.answerCounts, itemStyle: { color: '#67C23A' } }
          ]
        })
      })
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 10px 0;
}
.stat-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}
.stat-card {
  flex: 1;
  min-width: 180px;
}
.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-icon {
  font-size: 48px;
  opacity: 0.6;
}
.chart-row {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}
.chart-card {
  flex: 1;
  min-width: 400px;
}
.chart-header {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}
.chart-container {
  height: 280px;
}
</style>
