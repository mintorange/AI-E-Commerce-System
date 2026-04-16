<template>
  <div class="user-center">
    <div class="user-header">
      <div class="user-avatar">
        <el-avatar :size="80" :src="userInfo.avatar">
          {{ userInfo.nickname?.[0] || '用户' }}
        </el-avatar>
      </div>
      <div class="user-info">
        <h2>{{ userInfo.nickname || '用户' }}</h2>
        <p>用户名: {{ userInfo.username }}</p>
        <p>邮箱: {{ userInfo.email || '未绑定' }}</p>
      </div>
    </div>
    <div class="user-menu">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="menu-card" @click="$router.push('/user/addresses')">
            <el-icon :size="32"><Location /></el-icon>
            <span>收货地址</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="menu-card" @click="$router.push('/orders')">
            <el-icon :size="32"><List /></el-icon>
            <span>我的订单</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="menu-card" @click="handleEditProfile">
            <el-icon :size="32"><User /></el-icon>
            <span>个人信息</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="menu-card" @click="handleChangePassword">
            <el-icon :size="32"><Lock /></el-icon>
            <span>修改密码</span>
          </div>
        </el-col>
      </el-row>
    </div>
    <!-- Edit Profile Dialog -->
    <el-dialog v-model="editProfileVisible" title="编辑个人信息" width="500px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editProfileVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>
    <!-- Change Password Dialog -->
    <el-dialog v-model="changePasswordVisible" title="修改密码" width="500px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changePasswordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, List, User, Lock } from '@element-plus/icons-vue'
import { userApi } from '../../api'

const userInfo = ref({})
const editProfileVisible = ref(false)
const changePasswordVisible = ref(false)
const profileForm = ref({ nickname: '', email: '', phone: '' })
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const fetchUserInfo = async () => {
  try {
    const data = await userApi.getProfile()
    userInfo.value = data || {}
  } catch (e) {
    console.error(e)
  }
}

const handleEditProfile = () => {
  profileForm.value = {
    nickname: userInfo.value.nickname || '',
    email: userInfo.value.email || '',
    phone: userInfo.value.phone || ''
  }
  editProfileVisible.value = true
}

const handleSaveProfile = async () => {
  try {
    await userApi.updateProfile(profileForm.value)
    ElMessage.success('保存成功')
    editProfileVisible.value = false
    fetchUserInfo()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const handleChangePassword = () => {
  passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  changePasswordVisible.value = true
}

const handleSavePassword = async () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次密码输入不一致')
    return
  }
  try {
    await userApi.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功')
    changePasswordVisible.value = false
  } catch (e) {
    ElMessage.error('密码修改失败')
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.user-center {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #eee;
  margin-bottom: 24px;
}

.user-info h2 {
  font-size: 24px;
  margin-bottom: 8px;
}

.user-info p {
  color: #909399;
  margin-bottom: 4px;
}

.user-menu {
  margin-top: 24px;
}

.menu-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.menu-card:hover {
  background: #ecf5ff;
  transform: translateY(-4px);
}

.menu-card span {
  margin-top: 12px;
  font-size: 14px;
}
</style>
