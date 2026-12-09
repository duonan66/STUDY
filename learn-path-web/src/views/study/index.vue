<template>
  <div class="study-page">
    <el-card>
      <div slot="header" class="section-header">
        <span>学习测评</span>
      </div>
      <div class="knowledge-select">
        <span>选择知识点：</span>
        <el-select v-model="selectedKnowledgeId" filterable clearable placeholder="请选择知识点" style="width: 300px" @change="loadQuestions">
          <el-option v-for="item in knowledgeList" :key="item.id" :label="item.name" :value="item.id"></el-option>
        </el-select>
      </div>

      <div v-if="questions.length === 0" class="empty-state">
        <el-empty description="请选择知识点开始测评"></el-empty>
      </div>

      <div v-else class="question-list">
        <div v-for="(q, index) in questions" :key="q.id" class="question-item">
          <div class="question-header">
            <span class="question-num">第{{ index + 1 }}题</span>
            <el-tag size="mini" v-if="q.type === 1">单选</el-tag>
            <el-tag size="mini" type="warning" v-else-if="q.type === 2">多选</el-tag>
            <el-tag size="mini" type="info" v-else-if="q.type === 3">判断</el-tag>
            <el-tag size="mini" type="success" v-if="q.submitted && q.isCorrect">正确</el-tag>
            <el-tag size="mini" type="danger" v-if="q.submitted && !q.isCorrect">错误</el-tag>
          </div>
          <p class="question-title">{{ q.title }}</p>
          <div class="options" v-if="q.type !== 3">
            <el-radio-group v-model="q.userAnswer" v-if="q.type === 1" :disabled="q.submitted">
              <el-radio v-for="(opt, oi) in parseOptions(q.options)" :key="oi" :label="String.fromCharCode(65 + oi)" class="option-item">
                {{ String.fromCharCode(65 + oi) }}. {{ opt.text }}
              </el-radio>
            </el-radio-group>
            <el-checkbox-group v-model="q.userAnswerArr" v-if="q.type === 2" :disabled="q.submitted">
              <el-checkbox v-for="(opt, oi) in parseOptions(q.options)" :key="oi" :label="String.fromCharCode(65 + oi)" class="option-item">
                {{ String.fromCharCode(65 + oi) }}. {{ opt.text }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
          <div class="options" v-else>
            <el-radio-group v-model="q.userAnswer" :disabled="q.submitted">
              <el-radio label="对" class="option-item">对</el-radio>
              <el-radio label="错" class="option-item">错</el-radio>
            </el-radio-group>
          </div>
          <div v-if="!q.submitted" style="margin-top: 10px">
            <el-button type="primary" size="small" @click="submitAnswer(q)">提交</el-button>
          </div>
          <div v-if="q.submitted" class="answer-info">
            <p>本题已由系统判分，标准答案与解析不在此处展示，请以课程资料为准。</p>
            <p v-if="q.mastery !== null">该知识点当前掌握度：{{ q.mastery }}%</p>
            <p v-if="q.analysis">解析：{{ q.analysis }}</p>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      knowledgeList: [],
      selectedKnowledgeId: null,
      questions: []
    }
  },
  computed: {
    currentCourseId() {
      return this.$store.getters.currentCourseId
    }
  },
  watch: {
    currentCourseId() {
      this.loadKnowledge()
      this.selectedKnowledgeId = null
      this.questions = []
    }
  },
  created() {
    this.loadKnowledge()
    if (this.$route.query.knowledgeId) {
      this.selectedKnowledgeId = Number(this.$route.query.knowledgeId)
      this.loadQuestions()
    }
  },
  methods: {
    parseOptions(options) {
      if (!options) return []
      try {
        return JSON.parse(options)
      } catch (e) {
        return []
      }
    },
    loadKnowledge() {
      if (this.currentCourseId) {
        request.get('/course/' + this.currentCourseId + '/knowledge-points').then(res => {
          this.knowledgeList = (res.data || []).map(k => ({ id: k.knowledgeId, name: k.name }))
        }).catch(() => {})
      } else {
        request.get('/knowledge/front/list').then(res => {
          this.knowledgeList = res.data || []
        }).catch(() => {})
      }
    },
    loadQuestions() {
      if (!this.selectedKnowledgeId) {
        this.questions = []
        return
      }
      request.get('/question/front/list', {
        params: { knowledgeId: this.selectedKnowledgeId, courseId: this.currentCourseId }
      }).then(res => {
        this.questions = (res.data || []).map(q => ({
          ...q,
          userAnswer: '',
          userAnswerArr: [],
          submitted: false,
          isCorrect: false,
          mastery: null
        }))
      }).catch(() => {})
    },
    submitAnswer(q) {
      let answer = q.type === 2 ? q.userAnswerArr.slice().sort().join('') : q.userAnswer
      if (!answer) {
        this.$message.warning('请选择答案')
        return
      }
      request.post('/study/answer/submit', {
        questionId: q.id,
        userAnswer: answer,
        courseId: this.currentCourseId
      }).then(res => {
        const data = res.data || {}
        q.submitted = true
        q.isCorrect = !!data.correct
        q.mastery = data.mastery
        if (q.isCorrect) {
          this.$message.success('回答正确，该知识点掌握度 ' + (data.mastery == null ? '-' : data.mastery + '%'))
        } else {
          this.$message.error('回答错误，该知识点掌握度 ' + (data.mastery == null ? '-' : data.mastery + '%'))
        }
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
.knowledge-select {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  font-size: 14px;
}
.question-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
}
.question-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.question-num {
  font-weight: bold;
  color: #409EFF;
}
.question-title {
  font-size: 15px;
  color: #333;
  margin-bottom: 15px;
  line-height: 1.6;
}
.option-item {
  display: block;
  margin-bottom: 10px;
}
.answer-info {
  margin-top: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
}
.answer-info p {
  margin-bottom: 5px;
}
</style>
