<template>
  <div class="personal-training-admin-page">
    <div class="page-header">
      <div>
        <h1>私教预约管理</h1>
        <p>统一查看会员私教预约安排，按教练、会员与状态快速检索</p>
      </div>
    </div>

    <div class="overview-grid">
      <el-card class="overview-card lava-card">
        <span>预约总数</span>
        <strong>{{ appointments.length }}</strong>
      </el-card>
      <el-card class="overview-card cyan-card">
        <span>待开始</span>
        <strong>{{ pendingCount }}</strong>
      </el-card>
      <el-card class="overview-card emerald-card">
        <span>已完成</span>
        <strong>{{ completedCount }}</strong>
      </el-card>
      <el-card class="overview-card slate-card">
        <span>已取消</span>
        <strong>{{ cancelledCount }}</strong>
      </el-card>
    </div>

    <el-card class="search-card">
      <el-row :gutter="16">
        <el-col :xs="24" :md="10">
          <el-input v-model="searchKey" placeholder="搜索会员 / 教练 / 备注" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-col>
        <el-col :xs="24" :md="6">
          <el-select v-model="statusFilter" style="width: 100%">
            <el-option label="全部状态" value="all" />
            <el-option label="待开始" value="pending" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-col>
        <el-col :xs="24" :md="8" class="actions-cell">
          <el-button @click="loadAppointments" :loading="loading">刷新数据</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <el-table :data="filteredAppointments" v-loading="loading" style="width:100%">
        <el-table-column prop="memberName" label="会员" min-width="120" />
        <el-table-column prop="memberAccount" label="会员账号" min-width="130" />
        <el-table-column prop="coachName" label="教练" min-width="120" />
        <el-table-column prop="coachPhone" label="教练电话" min-width="130" />
        <el-table-column label="预约日期" min-width="120">
          <template #default="{ row }">{{ row.appointmentDate }}</template>
        </el-table-column>
        <el-table-column label="时段" min-width="150">
          <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" min-width="180" show-overflow-tooltip />
      </el-table>
      <el-empty v-if="!loading && filteredAppointments.length === 0" description="暂无私教预约数据" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getAllPersonalTrainingAppointments } from '@/api/personalTraining'

const loading = ref(false)
const appointments = ref([])
const searchKey = ref('')
const statusFilter = ref('all')

const pendingCount = computed(() => appointments.value.filter(item => item.status === 'pending' || !item.status).length)
const completedCount = computed(() => appointments.value.filter(item => item.status === 'completed').length)
const cancelledCount = computed(() => appointments.value.filter(item => item.status === 'cancelled').length)

const filteredAppointments = computed(() => {
  const keyword = searchKey.value.trim().toLowerCase()
  return appointments.value.filter(item => {
    const matchKeyword = !keyword ||
      item.memberName?.toLowerCase().includes(keyword) ||
      item.memberAccount?.toLowerCase().includes(keyword) ||
      item.coachName?.toLowerCase().includes(keyword) ||
      item.remarks?.toLowerCase().includes(keyword)
    const matchStatus = statusFilter.value === 'all' || (item.status || 'pending') === statusFilter.value
    return matchKeyword && matchStatus
  })
})

const statusText = (status) => {
  if (status === 'completed') return '已完成'
  if (status === 'cancelled') return '已取消'
  return '待开始'
}

const statusTagType = (status) => {
  if (status === 'completed') return 'success'
  if (status === 'cancelled') return 'info'
  return 'warning'
}

const loadAppointments = async () => {
  loading.value = true
  try {
    const res = await getAllPersonalTrainingAppointments()
    appointments.value = res.success ? (res.data || []) : []
  } catch (error) {
    ElMessage.error('加载私教预约数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAppointments()
})
</script>

<style scoped>
.personal-training-admin-page { max-width: 1400px; margin: 0 auto; }
.page-header { margin-bottom: 20px; }
.page-header h1 { margin: 0; font-size: 30px; color: var(--text-primary); }
.page-header p { margin-top: 8px; color: var(--text-secondary); }
.overview-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; margin-bottom: 20px; }
.overview-card { border-radius: 18px; color: #fff; }
.overview-card :deep(.el-card__body) { display: flex; flex-direction: column; gap: 10px; }
.overview-card span { font-size: 13px; opacity: 0.88; }
.overview-card strong { font-size: 30px; }
.lava-card { background: linear-gradient(135deg, #7c2d12, #ea580c); }
.cyan-card { background: linear-gradient(135deg, #164e63, #06b6d4); }
.emerald-card { background: linear-gradient(135deg, #14532d, #22c55e); }
.slate-card { background: linear-gradient(135deg, #334155, #64748b); }
.search-card, .table-card { border-radius: 18px; margin-bottom: 20px; }
.actions-cell { display: flex; justify-content: flex-end; }
@media (max-width: 960px) { .overview-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 768px) { .overview-grid { grid-template-columns: 1fr; } .actions-cell { justify-content: flex-start; margin-top: 12px; } }
</style>
