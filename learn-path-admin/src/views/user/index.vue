<template>
  <div class="page-container">
    <el-card>
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input v-model="queryParams.username" placeholder="用户名" clearable style="width: 200px; margin-right: 10px" @keyup.enter.native="handleSearch"></el-input>
          <el-select v-model="queryParams.role" placeholder="角色" clearable style="width: 120px; margin-right: 10px">
            <el-option label="学生" :value="1"></el-option>
            <el-option label="教师" :value="2"></el-option>
            <el-option label="管理员" :value="3"></el-option>
          </el-select>
          <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 120px; margin-right: 10px">
            <el-option label="启用" :value="1"></el-option>
            <el-option label="禁用" :value="0"></el-option>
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
        <el-table-column prop="username" label="用户名" min-width="120"></el-table-column>
        <el-table-column prop="realName" label="真实姓名" min-width="120"></el-table-column>
        <el-table-column label="头像" width="80">
          <template slot-scope="scope">
            <el-avatar v-if="scope.row.avatar" :src="getImageUrl(scope.row.avatar)" :size="36"></el-avatar>
            <el-avatar v-else icon="el-icon-user-solid" :size="36"></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130"></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="160"></el-table-column>
        <el-table-column label="角色" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.role === 1">学生</el-tag>
            <el-tag v-else-if="scope.row.role === 2" type="success">教师</el-tag>
            <el-tag v-else-if="scope.row.role === 3" type="danger">管理员</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editForm" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" :disabled="!!editForm.id"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="editForm.password" type="password" show-password :placeholder="editForm.id ? '不修改请留空' : '请输入密码'"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName"></el-input>
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="/api/common/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <el-avatar v-if="editForm.avatar" :src="getImageUrl(editForm.avatar)" :size="80"></el-avatar>
            <div v-else class="upload-placeholder">
              <i class="el-icon-plus"></i>
              <span>上传头像</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%">
            <el-option label="学生" :value="1"></el-option>
            <el-option label="教师" :value="2"></el-option>
            <el-option label="管理员" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="启用" :value="1"></el-option>
            <el-option label="禁用" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="用户详情" :visible.sync="detailVisible" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ detailData.realName }}</el-descriptions-item>
        <el-descriptions-item label="头像">
          <el-avatar v-if="detailData.avatar" :src="getImageUrl(detailData.avatar)" :size="60"></el-avatar>
          <el-avatar v-else icon="el-icon-user-solid" :size="60"></el-avatar>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detailData.email }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag v-if="detailData.role === 1">学生</el-tag>
          <el-tag v-else-if="detailData.role === 2" type="success">教师</el-tag>
          <el-tag v-else-if="detailData.role === 3" type="danger">管理员</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'
import { phoneValidator, emailValidator, usernameValidator } from '../../utils/validate'

export default {
  data() {
    return {
      tableData: [],
      total: 0,
      queryParams: { page: 1, limit: 10, username: '', role: null, status: null },
      dialogVisible: false,
      dialogTitle: '',
      editForm: {},
      editRules: {
        username: [{ required: true, validator: usernameValidator, trigger: 'blur' }],
        phone: [{ validator: phoneValidator, trigger: 'blur' }],
        email: [{ validator: emailValidator, trigger: 'blur' }]
      },
      detailVisible: false,
      detailData: {}
    }
  },
  computed: {
    uploadHeaders() {
      return { Authorization: localStorage.getItem('token') }
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    getImageUrl,
    loadData() {
      request.get('/user/page', { params: this.queryParams }).then(res => {
        this.tableData = res.data.records
        this.total = res.data.total
      }).catch(() => {})
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { page: 1, limit: 10, username: '', role: null, status: null }
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增用户'
      this.editForm = { username: '', password: '', realName: '', avatar: '', phone: '', email: '', role: 1, status: 1 }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleEdit(row) {
      this.dialogTitle = '编辑用户'
      this.editForm = { ...row, password: '' }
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
        if (!data.password) delete data.password
        request.post('/user/save', data).then(() => {
          this.$message.success(data.id ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
        }).catch(() => {})
      })
    },
    handleDelete(row) {
      this.$confirm('确定删除该用户吗？', '提示', { type: 'warning' }).then(() => {
        request.delete('/user/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadData()
        }).catch(() => {})
      }).catch(() => {})
    },
    handleAvatarSuccess(res) {
      this.editForm.avatar = res.data.url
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
.upload-placeholder {
  width: 80px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
  cursor: pointer;
}
.upload-placeholder:hover {
  border-color: #409EFF;
}
.upload-placeholder i {
  font-size: 20px;
  margin-bottom: 4px;
}
</style>
