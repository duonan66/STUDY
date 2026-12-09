<template>
  <div class="page-container">
    <el-card>
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input v-model="queryParams.title" placeholder="题目内容" clearable style="width: 200px; margin-right: 10px" @keyup.enter.native="handleSearch"></el-input>
          <el-select v-model="queryParams.type" placeholder="题型" clearable style="width: 120px; margin-right: 10px">
            <el-option label="单选" :value="1"></el-option>
            <el-option label="多选" :value="2"></el-option>
            <el-option label="判断" :value="3"></el-option>
          </el-select>
          <el-select v-model="queryParams.knowledgeId" filterable clearable placeholder="知识点" style="width: 150px; margin-right: 10px">
            <el-option v-for="item in knowledgeOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </div>
        <div class="toolbar-right">
          <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
        </div>
      </div>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="title" label="题目内容" min-width="250" show-overflow-tooltip></el-table-column>
        <el-table-column label="题型" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.type === 1">单选</el-tag>
            <el-tag v-else-if="scope.row.type === 2" type="warning">多选</el-tag>
            <el-tag v-else-if="scope.row.type === 3" type="info">判断</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="80"></el-table-column>
        <el-table-column label="难度" width="120">
          <template slot-scope="scope">
            <el-rate v-model="scope.row.difficulty" disabled :max="5"></el-rate>
          </template>
        </el-table-column>
        <el-table-column label="知识点" min-width="120">
          <template slot-scope="scope">{{ getKnowledgeName(scope.row.knowledgeId) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; text-align: right"
        @current-change="handlePageChange"
        :current-page="queryParams.page"
        :page-size="queryParams.limit"
        :total="total"
        layout="total, prev, pager, next, jumper"
      ></el-pagination>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="editForm" :rules="editRules" ref="editForm" label-width="100px">
        <el-form-item label="题目内容" prop="title">
          <el-input v-model="editForm.title" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-select v-model="editForm.type" style="width: 100%" @change="handleTypeChange">
            <el-option label="单选" :value="1"></el-option>
            <el-option label="多选" :value="2"></el-option>
            <el-option label="判断" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="选项" v-if="editForm.type !== 3">
          <div v-for="(opt, index) in optionList" :key="index" style="margin-bottom: 8px; display: flex; align-items: center">
            <span style="width: 30px; font-weight: bold">{{ String.fromCharCode(65 + index) }}.</span>
            <el-input v-model="optionList[index].text" style="flex: 1"></el-input>
            <el-button v-if="optionList.length > 2" type="text" icon="el-icon-delete" @click="optionList.splice(index, 1)" style="margin-left: 8px"></el-button>
          </div>
          <el-button type="text" icon="el-icon-plus" @click="optionList.push({ text: '' })" v-if="optionList.length < 6">添加选项</el-button>
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <el-input v-model="editForm.answer" placeholder="单选填A/B/C/D，多选填AB/AC等，判断填对/错"></el-input>
        </el-form-item>
        <el-form-item label="答案解析">
          <el-input v-model="editForm.analysis" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="难度">
          <el-rate v-model="editForm.difficulty" :max="5" show-text :texts="['简单', '较易', '中等', '较难', '困难']"></el-rate>
        </el-form-item>
        <el-form-item label="关联知识点">
          <el-select v-model="editForm.knowledgeId" filterable clearable placeholder="选择知识点" style="width: 100%">
            <el-option v-for="item in knowledgeOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="试题详情" :visible.sync="detailVisible" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="题目内容">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="题型">
          <el-tag v-if="detailData.type === 1">单选</el-tag>
          <el-tag v-else-if="detailData.type === 2" type="warning">多选</el-tag>
          <el-tag v-else-if="detailData.type === 3" type="info">判断</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="选项">
          <div v-for="(opt, index) in parseOptions(detailData.options)" :key="index">
            {{ String.fromCharCode(65 + index) }}. {{ opt.text }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="正确答案">{{ detailData.answer }}</el-descriptions-item>
        <el-descriptions-item label="答案解析">{{ detailData.analysis }}</el-descriptions-item>
        <el-descriptions-item label="难度">
          <el-rate :value="detailData.difficulty" disabled :max="5"></el-rate>
        </el-descriptions-item>
        <el-descriptions-item label="知识点">{{ getKnowledgeName(detailData.knowledgeId) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      tableData: [],
      total: 0,
      queryParams: { page: 1, limit: 10, title: '', type: null, knowledgeId: null },
      dialogVisible: false,
      dialogTitle: '',
      editForm: {},
      editRules: {
        title: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
        type: [{ required: true, message: '请选择题型', trigger: 'change' }],
        answer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }]
      },
      optionList: [{ text: '' }, { text: '' }, { text: '' }, { text: '' }],
      detailVisible: false,
      detailData: {},
      knowledgeOptions: []
    }
  },
  created() {
    this.loadData()
    this.loadKnowledgeOptions()
  },
  methods: {
    getKnowledgeName(id) {
      if (!id) return '-'
      const item = this.knowledgeOptions.find(k => k.id === id)
      return item ? item.name : id
    },
    parseOptions(options) {
      if (!options) return []
      try {
        return JSON.parse(options)
      } catch (e) {
        return []
      }
    },
    loadData() {
      request.get('/question/page', { params: this.queryParams }).then(res => {
        this.tableData = res.data.records
        this.total = res.data.total
      }).catch(() => {})
    },
    loadKnowledgeOptions() {
      request.get('/knowledge/front/list').then(res => {
        this.knowledgeOptions = res.data
      }).catch(() => {})
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { page: 1, limit: 10, title: '', type: null, knowledgeId: null }
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    handleTypeChange(type) {
      if (type === 3) {
        this.optionList = [{ text: '对' }, { text: '错' }]
      } else {
        this.optionList = [{ text: '' }, { text: '' }, { text: '' }, { text: '' }]
      }
    },
    handleAdd() {
      this.dialogTitle = '新增试题'
      this.editForm = { title: '', type: 1, options: '', answer: '', analysis: '', difficulty: 1, knowledgeId: null }
      this.optionList = [{ text: '' }, { text: '' }, { text: '' }, { text: '' }]
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleEdit(row) {
      this.dialogTitle = '编辑试题'
      this.editForm = { ...row }
      this.optionList = this.parseOptions(row.options)
      if (this.optionList.length === 0) {
        this.optionList = [{ text: '' }, { text: '' }, { text: '' }, { text: '' }]
      }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleDetail(row) {
      this.detailData = row
      this.detailVisible = true
    },
    handleSubmit() {
      this.$refs.editForm.validate(valid => {
        if (!valid) return
        const data = { ...this.editForm }
        data.options = JSON.stringify(this.optionList)
        request.post('/question/save', data).then(() => {
          this.$message.success(data.id ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
        }).catch(() => {})
      })
    },
    handleDelete(row) {
      this.$confirm('确定删除该试题？', '提示', { type: 'warning' }).then(() => {
        request.delete('/question/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadData()
        }).catch(() => {})
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}
.toolbar-left {
  display: flex;
  align-items: center;
}
</style>
