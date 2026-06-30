<template>
  <div class="reminder-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">续费提醒管理</h1>
        <p class="page-subtitle">管理会员到期提醒规则，手动发送续费通知</p>
      </div>
      <div class="header-actions">
        <el-button type="warning" @click="triggerManualCheck" :loading="checking">
          立即执行到期检查
        </el-button>
        <el-button type="primary" @click="openSendDialog">
          手动发送提醒
        </el-button>
      </div>
    </div>

    <!-- 提醒配置卡片 -->
    <el-card class="config-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">⚙️ 提醒规则配置</span>
          <el-button size="small" type="primary" @click="saveConfigs" :loading="savingConfig">保存配置</el-button>
        </div>
      </template>
      <el-table :data="configs" v-loading="configLoading">
        <el-table-column prop="daysBefore" label="提前天数" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.daysBefore" :min="1" :max="365" size="small" style="width:90px" />
          </template>
        </el-table-column>
        <el-table-column prop="reminderLevel" label="级别" width="120">
          <template #default="{ row }">
            <el-select v-model="row.reminderLevel" size="small">
              <el-option value="info" label="普通(蓝)" />
              <el-option value="warning" label="警告(黄)" />
              <el-option value="danger" label="紧急(红)" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="messageTemplate" label="消息模板">
          <template #default="{ row }">
            <el-input v-model="row.messageTemplate" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="isEnabled" label="启用" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.isEnabled" :active-value="1" :inactive-value="0" />
          </template>
        </el-table-column>
      </el-table>
      <div class="template-hint">
        <el-alert type="info" :closable="false"
          description="模板变量：{name}=姓名, {days}=剩余天数, {expireDate}=到期日期, {cardClass}=卡类型" />
      </div>
    </el-card>

    <!-- 即将到期会员 -->
    <el-card class="expiring-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">⚠️ 即将到期会员</span>
          <div class="header-right">
            <el-select v-model="expiringDays" @change="loadExpiring" size="small" style="width:120px;margin-right:8px">
              <el-option :value="7" label="7天内" />
              <el-option :value="14" label="14天内" />
              <el-option :value="30" label="30天内" />
              <el-option :value="60" label="60天内" />
            </el-select>
            <el-button size="small" type="warning" @click="sendBatch" :loading="batchSending"
              :disabled="selectedMembers.length === 0">
              批量发送提醒 ({{ selectedMembers.length }})
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="expiringMembers" v-loading="expiringLoading"
        @selection-change="selectedMembers = $event" stripe>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="memberAccount" label="账号" width="130" />
        <el-table-column prop="memberName" label="姓名" width="100" />
        <el-table-column prop="memberPhone" label="手机" width="130" />
        <el-table-column prop="cardClass" label="卡类型" width="100" />
        <el-table-column prop="cardExpireDate" label="到期日期" width="120">
          <template #default="{ row }">
            <span :class="urgencyClass(row.cardExpireDate)">{{ formatDate(row.cardExpireDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="剩余天数" width="100">
          <template #default="{ row }">
            <el-tag :type="daysTag(daysLeft(row.cardExpireDate))" size="small">
              {{ daysLeft(row.cardExpireDate) }} 天
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="sendSingle(row)">发送提醒</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 手动发送弹窗 -->
    <el-dialog v-model="sendVisible" title="手动发送续费提醒" width="500px">
      <el-form :model="sendForm" label-width="100px">
        <el-form-item label="会员账号">
          <el-input v-model="sendForm.memberAccount" placeholder="输入会员账号" />
        </el-form-item>
        <el-form-item label="提醒消息">
          <el-input v-model="sendForm.message" type="textarea" :rows="4"
            placeholder="请输入提醒消息内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendVisible = false">取消</el-button>
        <el-button type="primary" @click="handleManualSend" :loading="sending">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpiringMembers, sendReminder } from '../../api/member'
import request from '../../api/request'

const checking = ref(false)
const configLoading = ref(false)
const savingConfig = ref(false)
const expiringLoading = ref(false)
const batchSending = ref(false)
const sending = ref(false)
const sendVisible = ref(false)
const expiringDays = ref(30)
const expiringMembers = ref([])
const selectedMembers = ref([])

const configs = ref([
  { daysBefore: 30, reminderLevel: 'info', messageTemplate: '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请注意安排续费时间。', isEnabled: 1 },
  { daysBefore: 14, reminderLevel: 'warning', messageTemplate: '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请尽快办理续费手续。', isEnabled: 1 },
  { daysBefore: 7, reminderLevel: 'warning', messageTemplate: '尊敬的{name}会员，您的会员卡即将在{days}天后（{expireDate}）到期！请及时续费，避免影响正常使用。', isEnabled: 1 },
  { daysBefore: 3, reminderLevel: 'danger', messageTemplate: '亲爱的{name}会员，您的会员卡还有{days}天（{expireDate}）到期！请立即续费，以免中断服务。', isEnabled: 1 },
  { daysBefore: 1, reminderLevel: 'danger', messageTemplate: '紧急提醒！{name}会员，您的会员卡明天（{expireDate}）即将到期！请今天务必办理续费，谢谢！', isEnabled: 1 }
])

const sendForm = ref({ memberAccount: '', message: '' })

const parseExpireDate = (value) => {
  if (value === null || value === undefined || value === '') return null

  if (value instanceof Date) {
    return Number.isNaN(value.getTime()) ? null : new Date(value.getTime())
  }

  if (typeof value === 'number' || /^\d+$/.test(String(value).trim())) {
    const numericValue = Number(value)
    if (Number.isNaN(numericValue)) return null
    const timestamp = String(Math.trunc(numericValue)).length <= 10 ? numericValue * 1000 : numericValue
    const date = new Date(timestamp)
    return Number.isNaN(date.getTime()) ? null : date
  }

  const normalizedValue = String(value).trim().replace(/\.0+$/, '')
  const directDate = new Date(normalizedValue)
  if (!Number.isNaN(directDate.getTime())) return directDate

  const [year, month, day] = normalizedValue.slice(0, 10).split(/[-/]/).map(Number)
  if ([year, month, day].some(Number.isNaN)) return null

  const date = new Date(year, month - 1, day)
  return Number.isNaN(date.getTime()) ? null : date
}

const daysLeft = (dateStr) => {
  const expireDate = parseExpireDate(dateStr)
  if (!expireDate) return 0
  expireDate.setHours(0, 0, 0, 0)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return Math.ceil((expireDate.getTime() - today.getTime()) / 86400000)
}
const formatDate = (dateStr) => {
  const date = parseExpireDate(dateStr)
  if (!date) return '--'
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}
const urgencyClass = (dateStr) => {
  const d = daysLeft(dateStr)
  return d <= 3 ? 'text-danger' : d <= 7 ? 'text-warning' : ''
}
const daysTag = (d) => d <= 3 ? 'danger' : d <= 7 ? 'warning' : 'info'

const loadExpiring = async () => {
  expiringLoading.value = true
  try {
    const res = await getExpiringMembers(expiringDays.value)
    if (res.success) expiringMembers.value = Array.isArray(res.data) ? res.data : []
    else expiringMembers.value = []
  } catch (e) {
    expiringMembers.value = []
    ElMessage.error('加载即将到期会员失败')
  } finally { expiringLoading.value = false }
}

const loadConfigs = async () => {
  configLoading.value = true
  try {
    const res = await request({ url: '/api/reminder-configs', method: 'get' })
    if (res.success && res.data?.length) {
      configs.value = res.data.map(c => ({
        configId: c.configId,
        daysBefore: c.daysBefore,
        reminderLevel: c.reminderLevel,
        messageTemplate: c.messageTemplate,
        isEnabled: c.isEnabled
      }))
    }
  } catch (e) {
  } finally { configLoading.value = false }
}

const saveConfigs = async () => {
  savingConfig.value = true
  try {
    const res = await request({ url: '/api/reminder-configs', method: 'put', data: configs.value })
    if (res.success) ElMessage.success('配置保存成功')
    else ElMessage.error(res.message || '保存失败')
  } catch (e) {
    ElMessage.warning('后端接口暂未实现，配置仅在前端展示')
  } finally { savingConfig.value = false }
}

const triggerManualCheck = async () => {
  try {
    await ElMessageBox.confirm('确认立即执行会员到期检查并发送通知？', '提示', { type: 'warning' })
  } catch {
    return
  }
  checking.value = true
  try {
    const res = await request({ url: '/api/notifications/check-expiry', method: 'post' })
    if (res.success) {
      ElMessage.success('到期检查已执行')
      await loadExpiring()
    } else {
      ElMessage.error(res.message || '执行失败')
    }
  } catch (e) {
    ElMessage.error('执行失败')
  } finally { checking.value = false }
}

const sendSingle = async (member) => {
  try {
    const res = await request({ url: `/api/notifications/send-expiry-reminder/${member.memberAccount}`, method: 'post' })
    if (res.success) ElMessage.success(`已向 ${member.memberName || member.memberAccount} 发送提醒`)
    else ElMessage.error(res.message || '发送失败')
  } catch (e) { ElMessage.error('发送失败') }
}

const sendBatch = async () => {
  if (!selectedMembers.value.length) return
  try {
    await ElMessageBox.confirm(`确认向选中的 ${selectedMembers.value.length} 位会员发送续费提醒？`, '批量发送', { type: 'warning' })
  } catch {
    return
  }
  batchSending.value = true
  let ok = 0, fail = 0
  for (const m of selectedMembers.value) {
    try {
      const res = await request({ url: `/api/notifications/send-expiry-reminder/${m.memberAccount}`, method: 'post' })
      if (res.success) ok++
      else fail++
    } catch {
      fail++
    }
  }
  batchSending.value = false
  ElMessage.success(`发送完成：成功 ${ok} 条，失败 ${fail} 条`)
}

const openSendDialog = () => {
  sendForm.value = { memberAccount: '', message: '尊敬的会员，您的会员卡即将到期，请及时续费。' }
  sendVisible.value = true
}

const handleManualSend = async () => {
  if (!sendForm.value.memberAccount) {
    ElMessage.warning('请输入会员账号')
    return
  }
  sending.value = true
  try {
    const res = await request({
      url: '/api/members/sendReminder',
      method: 'post',
      data: { memberAccount: sendForm.value.memberAccount, message: sendForm.value.message }
    })
    if (res.success) {
      ElMessage.success('发送成功')
      sendVisible.value = false
    } else {
      ElMessage.error(res.message || '发送失败')
    }
  } catch (e) {
    ElMessage.error('发送失败')
  } finally { sending.value = false }
}

onMounted(() => { loadExpiring(); loadConfigs() })
</script>

<style scoped>
.reminder-page { max-width: 1400px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; }
.page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.header-actions { display: flex; gap: 8px; }
.config-card, .expiring-card { border-radius: 12px; margin-bottom: 1.5rem; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 1rem; font-weight: 600; }
.header-right { display: flex; align-items: center; }
.template-hint { margin-top: 12px; }
.text-danger { color: #ef4444; font-weight: 600; }
.text-warning { color: #f59e0b; font-weight: 600; }
</style>
