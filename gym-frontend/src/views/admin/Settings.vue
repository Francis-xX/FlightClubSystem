<template>
  <div class="admin-settings">
    <el-card>
      <template #header>
        <h3>系统设置</h3>
      </template>
      
      <el-form label-width="150px">
        <el-divider content-position="left">基本设置</el-divider>
        
        <el-form-item label="俱乐部名称">
          <el-input v-model="settings.gymName" placeholder="请输入俱乐部名称" />
        </el-form-item>
        
        <el-form-item label="联系电话">
          <el-input v-model="settings.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-form-item label="联系邮箱">
          <el-input v-model="settings.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        
        <el-divider content-position="left">会员设置</el-divider>
        
        <el-form-item label="默认会员卡有效期">
          <el-input-number v-model="settings.defaultMembershipDays" :min="1" :max="365" />
          <span style="margin-left: 10px;">天</span>
        </el-form-item>
        
        <el-form-item label="允许自助注册">
          <el-switch v-model="settings.allowSelfRegister" />
        </el-form-item>
        
        <el-divider content-position="left">安全设置</el-divider>
        
        <el-form-item label="最大登录失败次数">
          <el-input-number v-model="settings.maxLoginAttempts" :min="3" :max="10" />
        </el-form-item>
        
        <el-form-item label="启用操作日志">
          <el-switch v-model="settings.enableLogging" />
        </el-form-item>
        
        <el-divider content-position="left">通知设置</el-divider>
        
        <el-form-item label="会员到期提醒">
          <el-switch v-model="settings.enableExpiryNotification" />
        </el-form-item>
        
        <el-form-item label="提前提醒天数">
          <el-input-number v-model="settings.expiryNotificationDays" :min="1" :max="30" />
          <span style="margin-left: 10px;">天</span>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存设置</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const settings = reactive({
  gymName: '默认搏击俱乐部',
  contactPhone: '12345678901',
  contactEmail: 'gym@example.com',
  defaultMembershipDays: 30,
  allowSelfRegister: true,
  maxLoginAttempts: 5,
  enableLogging: false,
  enableExpiryNotification: true,
  expiryNotificationDays: 7
})

const defaultSettings = { ...settings }

const handleSave = () => {
  ElMessage.success('设置保存成功')
}

const handleReset = () => {
  Object.assign(settings, defaultSettings)
  ElMessage.info('已重置为默认设置')
}
</script>

<style scoped>
.admin-settings {
  width: 100%;
}
</style>
