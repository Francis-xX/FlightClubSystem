<template>
  <div class="recharge-management-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><DataAnalysis /></el-icon>
        <span>充值管理</span>
      </h1>
      <p class="page-subtitle">查看和管理会员充值续费信息</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon success">
          <el-icon><SuccessFilled /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">已到账笔数</p>
          <p class="stat-value">{{ statistics.successCount }}</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon primary">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">已到账金额</p>
          <p class="stat-value">¥{{ statistics.successAmount }}</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon warning">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">待支付笔数</p>
          <p class="stat-value">{{ statistics.pendingCount }}</p>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon info">
          <el-icon><ShoppingCart /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">总充值笔数</p>
          <p class="stat-value">{{ statistics.totalCount }}</p>
        </div>
      </div>
    </div>

    <!-- 筛选和操作 -->
    <div class="filter-section custom-card">
      <div class="filter-controls">
        <el-input
          v-model="searchMemberAccount"
          placeholder="搜索会员账号"
          clearable
          style="width: 200px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select
          v-model="filterStatus"
          placeholder="筛选支付状态"
          clearable
          style="width: 150px"
        >
          <el-option label="已到账" value="已到账" />
          <el-option label="待支付" value="待支付" />
          <el-option label="已取消" value="已取消" />
        </el-select>

        <el-button type="primary" @click="loadRecharges">
          <el-icon><Refresh /></el-icon>
          <span>刷新</span>
        </el-button>

        <el-button @click="exportData">
          <el-icon><Download /></el-icon>
          <span>导出</span>
        </el-button>
      </div>
    </div>

    <!-- 充值记录表格 -->
    <div class="table-section custom-card">
      <template v-if="loading">
        <div class="recharge-skeleton-list">
          <div v-for="item in 6" :key="`recharge-skeleton-${item}`" class="recharge-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="recharge-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 56px" />
                  <el-skeleton-item variant="text" style="width: 100px" />
                  <el-skeleton-item variant="text" style="width: 84px" />
                  <el-skeleton-item variant="text" style="width: 84px" />
                  <el-skeleton-item variant="text" style="width: 92px" />
                  <el-skeleton-item variant="text" style="width: 150px" />
                  <el-skeleton-item variant="text" style="width: 84px" />
                  <el-skeleton-item variant="text" style="width: 84px" />
                  <el-skeleton-item variant="text" style="width: 100px" />
                  <el-skeleton-item variant="button" style="width: 48px; height: 28px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table
          :data="filteredRecharges"
          stripe
          style="width: 100%"
          :default-sort="{ prop: 'rechargeDate', order: 'descending' }"
        >
          <el-table-column prop="rechargeId" label="ID" width="80" />
          <el-table-column prop="memberAccount" label="会员账号" width="120" />
          <el-table-column prop="rechargeType" label="充值类型" width="100">
            <template #default="{ row }">
              <el-tag>{{ row.rechargeType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="rechargeAmount" label="充值金额" width="100">
            <template #default="{ row }">
              <span class="amount">¥{{ row.rechargeAmount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="rechargeDuration" label="有效期(天)" width="100" />
          <el-table-column prop="rechargeDate" label="充值时间" width="180" />
          <el-table-column prop="paymentMethod" label="支付方式" width="100">
            <template #default="{ row }">
              <el-tag type="info">{{ row.paymentMethod }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="paymentStatus" label="支付状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.paymentStatus === '已到账'" type="success">{{ row.paymentStatus }}</el-tag>
              <el-tag v-else-if="row.paymentStatus === '待支付'" type="warning">{{ row.paymentStatus }}</el-tag>
              <el-tag v-else type="info">{{ row.paymentStatus }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="newExpireDate" label="新到期日期" width="120" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewDetails(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="filteredRecharges.length === 0" description="暂无充值记录" />
      </template>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailsVisible" title="充值详情" width="500px">
      <div v-if="selectedRecharge" class="details-content">
        <div class="detail-item">
          <span class="label">充值ID：</span>
          <span class="value">{{ selectedRecharge.rechargeId }}</span>
        </div>
        <div class="detail-item">
          <span class="label">会员账号：</span>
          <span class="value">{{ selectedRecharge.memberAccount }}</span>
        </div>
        <div class="detail-item">
          <span class="label">充值类型：</span>
          <span class="value">{{ selectedRecharge.rechargeType }}</span>
        </div>
        <div class="detail-item">
          <span class="label">充值金额：</span>
          <span class="value amount">¥{{ selectedRecharge.rechargeAmount }}</span>
        </div>
        <div class="detail-item">
          <span class="label">有效期：</span>
          <span class="value">{{ selectedRecharge.rechargeDuration }}天</span>
        </div>
        <div class="detail-item">
          <span class="label">充值时间：</span>
          <span class="value">{{ selectedRecharge.rechargeDate }}</span>
        </div>
        <div class="detail-item">
          <span class="label">支付方式：</span>
          <span class="value">{{ selectedRecharge.paymentMethod }}</span>
        </div>
        <div class="detail-item">
          <span class="label">支付状态：</span>
          <span class="value">
            <el-tag v-if="selectedRecharge.paymentStatus === '已到账'" type="success">
              {{ selectedRecharge.paymentStatus }}
            </el-tag>
            <el-tag v-else-if="selectedRecharge.paymentStatus === '待支付'" type="warning">
              {{ selectedRecharge.paymentStatus }}
            </el-tag>
            <el-tag v-else type="info">{{ selectedRecharge.paymentStatus }}</el-tag>
          </span>
        </div>
        <div class="detail-item">
          <span class="label">新到期日期：</span>
          <span class="value">{{ selectedRecharge.newExpireDate }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  SuccessFilled,
  Money,
  Clock,
  ShoppingCart,
  Search,
  Refresh,
  Download
} from '@element-plus/icons-vue'
import { 
  getAllRecharges, 
  getRechargeStatistics 
} from '../../api/recharge'

const recharges = ref([])
const statistics = ref({
  totalCount: 0,
  successCount: 0,
  totalAmount: '0.00',
  successAmount: '0.00',
  pendingCount: 0,
  pendingAmount: '0.00'
})
const loading = ref(false)
const searchMemberAccount = ref('')
const filterStatus = ref('')
const detailsVisible = ref(false)
const selectedRecharge = ref(null)

const filteredRecharges = computed(() => {
  return recharges.value.filter(item => {
    const matchAccount = !searchMemberAccount.value || 
                        item.memberAccount.includes(searchMemberAccount.value)
    const matchStatus = !filterStatus.value || item.paymentStatus === filterStatus.value
    return matchAccount && matchStatus
  })
})

const loadRecharges = async () => {
  loading.value = true
  try {
    const res = await getAllRecharges()
    if (res.success) {
      recharges.value = res.data || []
      ElMessage.success('加载成功')
    } else {
      ElMessage.error('加载失败')
    }
  } catch (error) {
    console.error('加载充值记录失败:', error)
    ElMessage.error('加载充值记录失败')
  } finally {
    loading.value = false
  }
}

const loadStatistics = async () => {
  try {
    const res = await getRechargeStatistics()
    if (res.success) {
      statistics.value = res.data
    }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

const viewDetails = (row) => {
  selectedRecharge.value = row
  detailsVisible.value = true
}

const exportData = () => {
  try {
    const headers = ['ID', '会员账号', '充值类型', '充值金额', '有效期', '充值时间', '支付方式', '支付状态', '新到期日期']
    const rows = filteredRecharges.value.map(item => [
      item.rechargeId,
      item.memberAccount,
      item.rechargeType,
      item.rechargeAmount,
      item.rechargeDuration,
      item.rechargeDate,
      item.paymentMethod,
      item.paymentStatus,
      item.newExpireDate
    ])

    let csv = headers.join(',') + '\n'
    rows.forEach(row => {
      csv += row.join(',') + '\n'
    })

    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    const url = URL.createObjectURL(blob)
    link.setAttribute('href', url)
    link.setAttribute('download', `充值记录_${new Date().getTime()}.csv`)
    link.style.visibility = 'hidden'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadRecharges()
  loadStatistics()
})
</script>

<style scoped>
.recharge-management-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 2rem 1rem;
}

.page-header {
  text-align: center;
  margin-bottom: 2rem;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-size: 2rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  color: var(--text-primary);
}

.page-subtitle {
  font-size: 1rem;
  color: var(--text-secondary);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: var(--bg-secondary);
  border-radius: 12px;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: white;
}

.stat-icon.success {
  background: linear-gradient(135deg, #10B981, #059669);
}

.stat-icon.primary {
  background: linear-gradient(135deg, #4F46E5, #4338CA);
}

.stat-icon.warning {
  background: linear-gradient(135deg, #F59E0B, #D97706);
}

.stat-icon.info {
  background: linear-gradient(135deg, #3B82F6, #1D4ED8);
}

.stat-content {
  flex: 1;
}

.stat-label {
  margin: 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.stat-value {
  margin: 0.5rem 0 0 0;
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--text-primary);
}

.filter-section {
  margin-bottom: 2rem;
  padding: 1.5rem;
}

.filter-controls {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
  align-items: center;
}

.table-section {
  padding: 1.5rem;
}

.recharge-skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recharge-skeleton-row {
  padding: 14px 0;
  border-bottom: 1px solid var(--el-border-color-light);
}

.recharge-skeleton-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.recharge-skeleton-content {
  display: grid;
  grid-template-columns: 56px 100px 84px 84px 92px 150px 84px 84px 100px 48px;
  gap: 12px;
  align-items: center;
}

.amount {
  color: var(--primary-color);
  font-weight: 600;
}

.details-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 0;
  border-bottom: 1px solid var(--border-color);
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item .label {
  font-weight: 600;
  color: var(--text-secondary);
  min-width: 100px;
}

.detail-item .value {
  color: var(--text-primary);
  text-align: right;
  flex: 1;
}

.detail-item .value.amount {
  color: var(--primary-color);
  font-weight: 600;
}

@media (max-width: 768px) {
  .recharge-management-container {
    padding: 1rem;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }

  .filter-controls {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-controls > * {
    width: 100% !important;
  }

  .recharge-skeleton-content {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
