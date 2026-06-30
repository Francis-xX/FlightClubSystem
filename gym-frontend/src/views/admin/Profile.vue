<template>
  <div class="admin-profile">
    <el-card>
      <template #header>
        <h3>个人资料</h3>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="profileRules"
        label-width="120px"
        v-loading="loading"
      >
        <el-form-item label="管理员账号">
          <el-input v-model="form.adminAccount" disabled />
        </el-form-item>

        <el-form-item label="姓名" prop="adminName">
          <el-input v-model="form.adminName" placeholder="请输入姓名" />
        </el-form-item>

        <el-form-item label="性别">
          <el-radio-group v-model="form.adminGender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="年龄" prop="adminAge">
          <el-input-number v-model="form.adminAge" :min="18" :max="70" />
        </el-form-item>

        <el-form-item label="电话" prop="adminPhone">
          <el-input v-model="form.adminPhone" placeholder="请输入电话号码" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="saveLoading">保存资料</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px;">
      <template #header>
        <h3>修改密码</h3>
      </template>

      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="120px"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input v-model="passwordForm.currentPassword" type="password" placeholder="请输入当前密码" show-password />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handlePasswordChange" :loading="pwdLoading">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../store/auth'
import { getAdminProfile, updateAdminProfile, changePassword } from '../../api/admin'

const authStore = useAuthStore()
const formRef = ref(null)
const passwordFormRef = ref(null)
const loading = ref(false)
const saveLoading = ref(false)
const pwdLoading = ref(false)

const form = reactive({
  adminAccount: '',
  adminName: '',
  adminGender: '男',
  adminAge: null,
  adminPhone: ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules = {
  adminName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  adminPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 加载个人资料
const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getAdminProfile()
    if (res.success && res.data) {
      form.adminAccount = res.data.adminAccount || ''
      form.adminName = res.data.adminName || ''
      form.adminGender = res.data.adminGender || '男'
      form.adminAge = res.data.adminAge || null
      form.adminPhone = res.data.adminPhone || ''
    } else {
      // 降级：从 store 读取账号
      if (authStore.userInfo) {
        form.adminAccount = authStore.userInfo.adminAccount || ''
      }
      ElMessage.warning(res.message || '加载个人资料失败')
    }
  } catch (e) {
    ElMessage.warning('加载个人资料失败，请检查网络')
    if (authStore.userInfo) {
      form.adminAccount = authStore.userInfo.adminAccount || ''
    }
  } finally {
    loading.value = false
  }
}

// 保存个人资料
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saveLoading.value = true
  try {
    const res = await updateAdminProfile({
      adminName: form.adminName,
      adminGender: form.adminGender,
      adminAge: form.adminAge,
      adminPhone: form.adminPhone
    })
    if (res.success) {
      ElMessage.success('个人资料保存成功')
    } else {
      ElMessage.error(res.message || '保存失败，请稍后重试')
    }
  } catch (e) {
    ElMessage.error('网络异常，保存失败')
  } finally {
    saveLoading.value = false
  }
}

// 修改密码
const handlePasswordChange = async () => {
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }

  pwdLoading.value = true
  try {
    const res = await changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.success) {
      ElMessage.success('密码修改成功')
      passwordForm.currentPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      ElMessage.error(res.message || '密码修改失败，请检查当前密码是否正确')
    }
  } catch (e) {
    ElMessage.error('网络异常，修改失败')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.admin-profile {
  width: 100%;
  max-width: 600px;
}
</style>
