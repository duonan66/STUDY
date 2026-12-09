<template>
  <div class="page-container">
    <el-card>
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input v-model="queryParams.name" placeholder="知识点名称" clearable style="width: 200px; margin-right: 10px" @keyup.enter.native="handleSearch"></el-input>
          <el-select v-model="queryParams.category" placeholder="分类" clearable style="width: 150px; margin-right: 10px" @change="handleSearch">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.name"></el-option>
          </el-select>
          <el-select v-model="queryParams.status" placeholder="审核状态" clearable style="width: 120px; margin-right: 10px" @change="handleSearch">
            <el-option label="待审核" :value="0"></el-option>
            <el-option label="已通过" :value="1"></el-option>
            <el-option label="已拒绝" :value="2"></el-option>
          </el-select>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </div>
        <div class="toolbar-right">
          <el-button type="success" icon="el-icon-share" @click="relationDialogVisible = true">关联管理</el-button>
          <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
        </div>
      </div>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="知识点名称" min-width="150"></el-table-column>
        <el-table-column prop="category" label="分类" width="120"></el-table-column>
        <el-table-column label="难度" width="120">
          <template slot-scope="scope">
            <el-rate v-model="scope.row.difficulty" disabled :max="5"></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
        <el-table-column label="审核状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 280 : 200">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <template v-if="isAdmin && scope.row.status === 0">
              <el-button size="mini" type="success" @click="handleAudit(scope.row, 1)">通过</el-button>
              <el-button size="mini" type="warning" @click="handleAudit(scope.row, 2)">拒绝</el-button>
            </template>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editForm" label-width="100px">
        <el-form-item label="知识点名称" prop="name">
          <el-input v-model="editForm.name"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.category" placeholder="请选择分类" filterable style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-rate v-model="editForm.difficulty" :max="5" show-text :texts="['简单', '较易', '中等', '较难', '困难']"></el-rate>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editForm.sort" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="知识点详情" :visible.sync="detailVisible" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="知识点名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ detailData.category }}</el-descriptions-item>
        <el-descriptions-item label="难度">
          <el-rate :value="detailData.difficulty" disabled :max="5"></el-rate>
        </el-descriptions-item>
        <el-descriptions-item label="排序">{{ detailData.sort }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ detailData.description }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
                <el-descriptions-item label="审核状态">
                  <el-tag v-if="detailData.status === 0" type="warning">待审核</el-tag>
                  <el-tag v-else-if="detailData.status === 1" type="success">已通过</el-tag>
                  <el-tag v-else type="danger">已拒绝</el-tag>
                </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog title="知识点关联管理" :visible.sync="relationDialogVisible" width="700px">
      <div style="margin-bottom: 15px">
        <el-form :inline="true" :model="relationForm">
          <el-form-item label="前置知识点">
            <el-select v-model="relationForm.fromId" filterable placeholder="选择前置知识点" style="width: 180px">
              <el-option v-for="item in knowledgeOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="后续知识点">
            <el-select v-model="relationForm.toId" filterable placeholder="选择后续知识点" style="width: 180px">
              <el-option v-for="item in knowledgeOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="relationForm.relationType" style="width: 120px">
              <el-option label="前置依赖" :value="1"></el-option>
              <el-option label="相关推荐" :value="2"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="权重">
            <el-input-number v-model="relationForm.weight" :min="1" :max="10" style="width: 130px"></el-input-number>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRelationSubmit">添加</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table :data="relationList" border stripe>
        <el-table-column label="前置知识点" min-width="150">
          <template slot-scope="scope">{{ getKnowledgeName(scope.row.fromId) }}</template>
        </el-table-column>
        <el-table-column label="后续知识点" min-width="150">
          <template slot-scope="scope">{{ getKnowledgeName(scope.row.toId) }}</template>
        </el-table-column>
        <el-table-column label="关系类型" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.relationType === 1">前置依赖</el-tag>
            <el-tag v-else type="info">相关推荐</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重" width="80"></el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button size="mini" type="danger" @click="handleRelationDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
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
      queryParams: { page: 1, limit: 10, name: '', category: '', status: null },
      dialogVisible: false,
      dialogTitle: '',
      editForm: {},
      editRules: {
        name: [{ required: true, message: '请输入知识点名称', trigger: 'blur' }]
      },
      detailVisible: false,
      detailData: {},
      relationDialogVisible: false,
      relationForm: { fromId: null, toId: null, relationType: 1, weight: 1 },
      relationList: [],
      knowledgeOptions: [],
      categoryList: []
    }
  },
  computed: {
    isAdmin() {
      const user = this.$store.getters.user
      return user && user.role === 3
    }
  },
  created() {
    this.loadData()
    this.loadKnowledgeOptions()
    this.loadCategoryList()
  },
  watch: {
    relationDialogVisible(val) {
      if (val) this.loadRelations()
    }
  },
  methods: {
    loadData() {
      const params = { ...this.queryParams }
      if (params.status === null || params.status === '') {
        delete params.status
      }
      request.get('/knowledge/page', { params }).then(res => {
        this.tableData = res.data.records
        this.total = res.data.total
      }).catch(() => {})
    },
    loadKnowledgeOptions() {
      request.get('/knowledge/front/list').then(res => {
        this.knowledgeOptions = res.data
      }).catch(() => {})
    },
    loadCategoryList() {
      request.get('/knowledge-category/list').then(res => {
        this.categoryList = res.data
      }).catch(() => {})
    },
    loadRelations() {
      request.get('/knowledge/relation/list').then(res => {
        this.relationList = res.data
      }).catch(() => {})
    },
    getKnowledgeName(id) {
      const item = this.knowledgeOptions.find(k => k.id === id)
      return item ? item.name : id
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { page: 1, limit: 10, name: '', category: '', status: null }
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增知识点'
      this.editForm = { name: '', category: '', difficulty: 1, sort: 0, description: '' }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleEdit(row) {
      this.dialogTitle = '编辑知识点'
      this.editForm = { ...row }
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
        request.post('/knowledge/save', this.editForm).then(() => {
          this.$message.success(this.editForm.id ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
          this.loadKnowledgeOptions()
        }).catch(() => {})
      })
    },
    handleDelete(row) {
      this.$confirm('删除知识点将同时删除相关关联关系，确定删除？', '提示', { type: 'warning' }).then(() => {
        request.delete('/knowledge/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadData()
          this.loadKnowledgeOptions()
        }).catch(() => {})
      }).catch(() => {})
    },
    handleRelationSubmit() {
      if (!this.relationForm.fromId || !this.relationForm.toId) {
        this.$message.warning('请选择前置和后续知识点')
        return
      }
      request.post('/knowledge/relation/save', this.relationForm).then(() => {
        this.$message.success('添加成功')
        this.relationForm = { fromId: null, toId: null, relationType: 1, weight: 1 }
        this.loadRelations()
      }).catch(() => {})
    },
    handleRelationDelete(row) {
      this.$confirm('确定删除该关联关系？', '提示', { type: 'warning' }).then(() => {
        request.delete('/knowledge/relation/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadRelations()
        }).catch(() => {})
      }).catch(() => {})
    },
    handleAudit(row, status) {
      const statusText = status === 1 ? '通过' : '拒绝'
      this.$confirm(`确定${statusText}该知识点的审核？`, '审核确认', { type: 'warning' }).then(() => {
        request.post('/knowledge/audit', null, { params: { id: row.id, status } }).then(() => {
          this.$message.success('审核成功')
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
