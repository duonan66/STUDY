<template>
  <div class="page-container">
    <el-card>
      <div slot="header">个人信息</div>
      <el-form :model="form" :rules="rules" ref="profileForm" label-width="80px" style="max-width: 500px">
        <el-form-item label="头像">
          <el-upload
            action="/api/common/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <el-avatar v-if="form.avatar" :src="getImageUrl(form.avatar)" :size="80"></el-avatar>
            <div v-else class="upload-placeholder">
              <i class="el-icon-plus"></i>
              <span>上传头像</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.password" type="password" show-password placeholder="不修改请留空"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'
import { phoneValidator, emailValidator } from '../../utils/validate'

export default {
  data() {
    return {
      form: {},
      rules: {
        phone: [{ validator: phoneValidator, trigger: 'blur' }],
        email: [{ validator: emailValidator, trigger: 'blur' }]
      }
    }
  },
  computed: {
    uploadHeaders() {
      return { Authorization: localStorage.getItem('token') }
    }
  },
  created() {
    this.loadProfile()
  },
  methods: {
    getImageUrl,
    loadProfile() {
      request.get('/user/info').then(res => {
        this.form = { ...res.data, password: '' }
      }).catch(() => {})
    },
    handleAvatarSuccess(res) {
      this.form.avatar = res.data.url
    },
    handleSubmit() {
      this.$refs.profileForm.validate(valid => {
        if (!valid) return
        const data = { ...this.form }
        if (!data.password) delete data.password
        request.post('/user/save', data).then(() => {
          this.$message.success('保存成功')
          this.$store.dispatch('getUserInfo')
        }).catch(() => {})
      })
    }
  }
}
</script>

<style scoped>
.upload-placeholder {
  width: 80px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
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
