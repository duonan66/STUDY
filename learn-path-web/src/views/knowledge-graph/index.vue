<template>
  <div class="knowledge-graph">
    <el-card>
      <div slot="header" class="section-header">
        <span>知识图谱可视化</span>
        <span class="legend">
          <span class="legend-item"><i class="dot" style="background: #67C23A"></i>掌握度 >= 80%</span>
          <span class="legend-item"><i class="dot" style="background: #E6A23C"></i>掌握度 60%-79%</span>
          <span class="legend-item"><i class="dot" style="background: #F56C6C"></i>掌握度 < 60%</span>
          <span class="legend-item"><i class="dot" style="background: #C0C4CC"></i>未答题</span>
        </span>
      </div>
      <div ref="graphChart" style="width: 100%; height: 550px"></div>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'
import * as echarts from 'echarts'

export default {
  data() {
    return {
      graphData: null,
      masteryMap: {},
      chart: null
    }
  },
  computed: {
    courseId() {
      return this.$store.getters.currentCourseId
    }
  },
  watch: {
    courseId() {
      this.loadData()
    }
  },
  created() {
    this.loadData()
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose()
    }
  },
  methods: {
    async loadData() {
      try {
        const graphRes = await request.get('/knowledge/front/graph', {
          params: { courseId: this.courseId || undefined }
        })
        this.graphData = graphRes.data
        if (this.$store.getters.isLogin) {
          const masteryRes = await request.get('/study/my/mastery', {
            params: { courseId: this.courseId || undefined }
          })
          const list = masteryRes.data || []
          this.masteryMap = {}
          list.forEach(item => {
            this.masteryMap[item.knowledgeId] = item.mastery
          })
        }
        if (this.chart) {
          this.chart.dispose()
        }
        this.$nextTick(() => this.renderChart())
      } catch (e) {}
    },
    getMasteryColor(knowledgeId) {
      const mastery = this.masteryMap[knowledgeId]
      if (mastery === undefined || mastery === null) return '#c0ccd3'
      if (mastery >= 80) return '#5fa88b'
      if (mastery >= 60) return '#d9a05b'
      return '#c96a6a'
    },
    renderChart() {
      if (!this.graphData) return
      this.chart = echarts.init(this.$refs.graphChart)
      const nodes = this.graphData.nodes.map(node => ({
        id: String(node.id),
        name: node.name,
        symbolSize: 30 + (node.difficulty || 1) * 8,
        category: node.category || '默认',
        itemStyle: {
          color: this.getMasteryColor(node.id)
        },
        label: {
          show: true,
          fontSize: 12
        },
        value: this.masteryMap[node.id] !== undefined ? this.masteryMap[node.id] : -1
      }))
      const links = this.graphData.links.map(link => ({
        source: String(link.fromId),
        target: String(link.toId),
        lineStyle: {
          color: link.relationType === 1 ? '#409EFF' : '#C0C4CC',
          width: link.relationType === 1 ? 2 : 1,
          type: link.relationType === 1 ? 'solid' : 'dashed',
          curveness: 0.2
        },
        symbol: ['none', 'arrow'],
        symbolSize: [0, 10]
      }))
      const categories = [...new Set(this.graphData.nodes.map(n => n.category || '默认'))].map(name => ({ name }))
      const option = {
        tooltip: {
          formatter: params => {
            if (params.dataType === 'node') {
              const mastery = params.data.value
              const masteryText = mastery >= 0 ? mastery + '%' : '未答题'
              return `${params.data.name}<br/>掌握度: ${masteryText}`
            }
            return ''
          }
        },
        series: [{
          type: 'graph',
          layout: 'force',
          data: nodes,
          links: links,
          categories: categories,
          roam: true,
          draggable: true,
          force: {
            repulsion: 300,
            edgeLength: [100, 200],
            gravity: 0.1
          },
          emphasis: {
            focus: 'adjacency',
            lineStyle: { width: 4 }
          }
        }]
      }
      this.chart.setOption(option)
      window.addEventListener('resize', () => this.chart && this.chart.resize())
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
.legend {
  font-size: 12px;
  font-weight: normal;
  color: #666;
}
.legend-item {
  margin-left: 15px;
}
.dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-right: 4px;
  vertical-align: middle;
}
</style>
