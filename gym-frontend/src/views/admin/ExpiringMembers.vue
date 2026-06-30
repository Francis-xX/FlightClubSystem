<template>
  <div class="expiring-members">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>到期提醒</h3>
          <div class="header-actions">
            <el-radio-group v-model="selectedDays" @change="loadExpiringMembers" size="default">
              <el-radio-button :label="7">7天内</el-radio-button>
              <el-radio-button :label="15">15天内</el-radio-button>
              <el-radio-button :label="30">30天内</el-radio-button>
            </el-radio-group>
            <el-button 
              type="warning" 
              @click="handleBatchRemind"
              :disabled="expiringMembers.length === 0"
            >
              批量发送提醒
            </el-button>
          </div>
        </div>
      </template>
      
      <el-alert
        v-if="expiringMembers.length > 0"
        :title="`共有 ${expiringMembers.length} 名会员即将到期`"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          建议及时联系会员进行续费提醒，避免会员流失
        </template>
      </el-alert>
      
      <el-table
        :data="expiringMembers"
        style="width: 100%"
        v-loading="loading"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="memberAccount" label="会员账号" width="120" />
        <el-table-column prop="memberName" label="姓名" width="100" />
        <el-table-column prop="memberPhone" label="电话" width="130" />
        <el-table-column prop="cardClass" label="会员卡类型" width="120" />
        <el-table-column prop="cardExpireDate" label="到期时间" width="120">
          <template #default="{ row }">
            {{ formatDate(row.cardExpireDate) }}
          </template>
        </el-table-column>
        <el-table-column label="剩余天数" width="120">
          <template #default="{ row }">
            <el-tag :type="getDaysType(row.cardExpireDate)" effect="dark">
              {{ getRemainingDays(row.cardExpireDate) }} 天
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.cardExpireDate)">
              {{ getStatusText(row.cardExpireDate) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button
              type="warning"
              size="small"
              @click="handleRemind(row)"
            >
              发送提醒
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty 
        v-if="!loading && expiringMembers.length === 0" 
        description="暂无即将到期的会员"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpiringMembers, sendReminder, sendBatchReminders } from '../../api/member'

const loading = ref(false)
const expiringMembers = ref([])
const selectedDays = ref(7) // 默认显示7天内到期的会员

const loadExpiringMembers = async () => {
  loading.value = true
  try {
    const res = await getExpiringMembers(selectedDays.value)
    if (res.success) {
      expiringMembers.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  const parsedDate = parseExpireDate(date)
  if (!parsedDate) return ''
  return parsedDate.toLocaleDateString('zh-CN')
}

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

  return null
}

const getRemainingDays = (expireDate) => {
  const expire = parseExpireDate(expireDate)
  if (!expire) return 0
  const now = new Date()
  now.setHours(0, 0, 0, 0)
  expire.setHours(0, 0, 0, 0)
  const days = Math.floor((expire.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
  return days < 0 ? 0 : days
}

const getDaysType = (expireDate) => {
  const days = getRemainingDays(expireDate)
  if (days <= 3) return 'danger'
  if (days <= 7) return 'warning'
  return 'success'
}

const getStatusType = (expireDate) => {
  const days = getRemainingDays(expireDate)
  if (days <= 0) return 'danger'
  if (days <= 3) return 'danger'
  if (days <= 7) return 'warning'
  return 'info'
}

const getStatusText = (expireDate) => {
  const days = getRemainingDays(expireDate)
  if (days <= 0) return '已过期'
  if (days <= 3) return '紧急'
  if (days <= 7) return '即将到期'
  return '正常'
}

const tableRowClassName = ({ row }) => {
  const days = getRemainingDays(row.cardExpireDate)
  if (days <= 3) return 'danger-row'
  if (days <= 7) return 'warning-row'
  return ''
}

const handleRemind = async (row) => {
  try {
    const days = getRemainingDays(row.cardExpireDate)
    const message = `尊敬的${row.memberName}会员，您的会员卡将在${days}天后到期，请及时续费以继续享受健身服务。`
    
    await ElMessageBox.confirm(
      `确定要向 ${row.memberName}（${row.memberPhone}）发送续费提醒吗？`,
      '发送提醒',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await sendReminder(row.memberAccount, message)
    if (res.success) {
      ElMessage.success(`已成功向 ${row.memberName} 发送续费提醒`)
    } else {
      ElMessage.error('发送提醒失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发送提醒失败')
    }
  }
}

const handleBatchRemind = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要向所有${selectedDays.value}天内到期的会员（共${expiringMembers.value.length}人）发送续费提醒吗？`,
      '批量发送提醒',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const messageTemplate = '尊敬的会员，您的会员卡即将到期，请及时续费以继续享受健身服务。'
    const res = await sendBatchReminders(selectedDays.value, messageTemplate)
    
    if (res.success) {
      ElMessage.success(`已成功向 ${expiringMembers.value.length} 名会员发送续费提醒`)
    } else {
      ElMessage.error('批量发送提醒失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量发送提醒失败')
    }
  }
}

onMounted(() => {
  loadExpiringMembers()
})
</script>

<style scoped>
.expiring-members {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

:deep(.danger-row) {
  background-color: #fef0f0;
}

:deep(.warning-row) {
  background-color: #fdf6ec;
}

:deep(.el-table .danger-row:hover > td) {
  background-color: #fde2e2 !important;
}

:deep(.el-table .warning-row:hover > td) {
  background-color: #faecd8 !important;
}
</style>
