<template>
  <div class="finance-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">财务报表</h1>
        <p class="page-subtitle">收入、支出与盈利概览</p>
      </div>
      <div class="header-actions">
        <el-button @click="syncRecharge" :loading="syncing">同步充值数据</el-button>
        <el-button type="primary" @click="openAddDialog">手动录入</el-button>
      </div>
    </div>

    <!-- 日期筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="10">
          <el-date-picker v-model="dateRange" type="daterange"
            start-placeholder="开始日期" end-placeholder="结束日期"
            value-format="YYYY-MM-DD" style="width:100%" @change="loadAll" />
        </el-col>
        <el-col :span="8">
          <el-button @click="setPreset('month')" :type="preset==='month'?'primary':'default'">本月</el-button>
          <el-button @click="setPreset('year')" :type="preset==='year'?'primary':'default'" style="margin-left:8px">本年</el-button>
          <el-button @click="setPreset('all')" :type="preset==='all'?'primary':'default'" style="margin-left:8px">全部</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 汇总卡片 -->
    <div class="summary-cards responsive-summary">
      <div class="sum-card">
        <div class="sum-icon" style="background:#d1fae5">💰</div>
        <div class="sum-body">
          <div class="sum-label">期间总收入</div>
          <div class="sum-value income">¥ {{ fmt(summary.totalIncome) }}</div>
        </div>
      </div>
      <div class="sum-card">
        <div class="sum-icon" style="background:#fee2e2">💸</div>
        <div class="sum-body">
          <div class="sum-label">期间总支出</div>
          <div class="sum-value expense">¥ {{ fmt(summary.totalExpense) }}</div>
        </div>
      </div>
      <div class="sum-card">
        <div class="sum-icon" :style="{ background: (summary.netProfit ?? 0) >= 0 ? '#dbeafe' : '#fce7f3' }">📈</div>
        <div class="sum-body">
          <div class="sum-label">净利润</div>
          <div class="sum-value" :class="(summary.netProfit ?? 0) >= 0 ? 'income' : 'expense'">¥ {{ fmt(summary.netProfit) }}</div>
        </div>
      </div>
      <div class="sum-card">
        <div class="sum-icon" style="background:#ede9fe">📋</div>
        <div class="sum-body">
          <div class="sum-label">记录条数</div>
          <div class="sum-value neutral">{{ summary.totalRecords ?? 0 }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row responsive-charts">
      <el-card class="chart-card">
        <template #header><span class="chart-title">📅 月度收支趋势（近12个月）</span></template>
        <div ref="barChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card">
        <template #header><span class="chart-title">🥧 收支分类占比（外圈收入 / 内圈支出）</span></template>
        <div ref="pieChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 明细表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span class="chart-title">📋 财务明细</span>
          <el-radio-group v-model="typeFilter" @change="filterRecords" size="small">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="收入">收入</el-radio-button>
            <el-radio-button value="支出">支出</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-table :data="filteredRecords" stripe v-loading="loading" style="width:100%" max-height="420" table-layout="auto">
        <el-table-column prop="recordDate" label="日期" min-width="120" />
        <el-table-column prop="recordType" label="类型" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.recordType === '收入' ? 'success' : 'danger'" size="small">{{ row.recordType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" min-width="120" />
        <el-table-column prop="amount" label="金额(¥)" min-width="120">
          <template #default="{ row }">
            <span :class="row.recordType === '收入' ? 'text-income' : 'text-expense'">
              {{ row.recordType === '收入' ? '+' : '-' }}{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="relatedAccount" label="关联账号" min-width="130" />
        <el-table-column prop="operator" label="操作员" min-width="100" />
        <el-table-column label="操作" min-width="90">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="handleDelete(row.recordId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 手动录入弹窗 -->
    <el-dialog v-model="addVisible" title="手动录入财务记录" width="480px">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="90px">
        <el-form-item label="日期" prop="recordDate">
          <el-date-picker v-model="addForm.recordDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="类型" prop="recordType">
          <el-radio-group v-model="addForm.recordType">
            <el-radio value="收入">收入</el-radio>
            <el-radio value="支出">支出</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="addForm.category" style="width:100%">
            <el-option v-for="c in currentCategories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="addForm.amount" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="addForm.description" placeholder="简要描述" />
        </el-form-item>
        <el-form-item label="操作员">
          <el-input v-model="addForm.operator" placeholder="操作人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd" :loading="adding">确认录入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getFinanceByRange, getMonthlyStatistics, getCategoryStatistics,
  getFinanceSummary, addFinanceRecord, deleteFinanceRecord, syncRechargeToFinance
} from '../../api/fitness'

const loading = ref(false)
const syncing = ref(false)
const adding = ref(false)
const addVisible = ref(false)
const addFormRef = ref(null)
const barChartRef = ref(null)
const pieChartRef = ref(null)
let barChart = null
let pieChart = null

const dateRange = ref(null)
const preset = ref('month')
const typeFilter = ref('')
const summary = ref({ totalIncome: 0, totalExpense: 0, netProfit: 0, totalRecords: 0 })
const allRecords = ref([])
const filteredRecords = ref([])

const incomeCategories = ['会员充值', '私教课', '纪念品销售', '其他收入']
const expenseCategories = ['员工工资', '水电费', '设备维护', '器材采购', '其他支出']
const currentCategories = computed(() =>
  addForm.value.recordType === '收入' ? incomeCategories : expenseCategories
)

const addForm = ref({
  recordDate: new Date().toISOString().slice(0, 10),
  recordType: '收入', category: '', amount: null, description: '', operator: '管理员'
})
const addRules = {
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  recordType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  category:   [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount:     [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const fmt = (v) => {
  if (v == null || v === '') return '0.00'
  return parseFloat(v).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const getDateRange = () => {
  if (dateRange.value && dateRange.value[0]) {
    return { startDate: dateRange.value[0], endDate: dateRange.value[1] }
  }
  const now = new Date()
  if (preset.value === 'month') {
    const start = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().slice(0, 10)
    const end = now.toISOString().slice(0, 10)
    return { startDate: start, endDate: end }
  }
  if (preset.value === 'year') {
    return { startDate: `${now.getFullYear()}-01-01`, endDate: now.toISOString().slice(0, 10) }
  }
  return { startDate: '2020-01-01', endDate: now.toISOString().slice(0, 10) }
}

const loadAll = async () => {
  loading.value = true
  const { startDate, endDate } = getDateRange()
  try {
    const [recRes, sumRes, monthRes, catRes] = await Promise.all([
      getFinanceByRange(startDate, endDate),
      getFinanceSummary(startDate, endDate),
      getMonthlyStatistics(),
      getCategoryStatistics(startDate, endDate)
    ])
    allRecords.value = recRes.data || []
    filterRecords()
    summary.value = sumRes.data || {}
    nextTick(() => {
      renderBarChart(monthRes.data || [])
      renderPieChart(catRes.data || [])
    })
  } finally { loading.value = false }
}

const filterRecords = () => {
  filteredRecords.value = typeFilter.value
    ? allRecords.value.filter(r => r.recordType === typeFilter.value)
    : allRecords.value
}

const setPreset = (p) => {
  preset.value = p
  dateRange.value = null
  loadAll()
}

const renderBarChart = (data) => {
  if (!barChartRef.value) return
  if (!barChart) barChart = echarts.init(barChartRef.value)
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出', '净利润'], top: 36 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: 88, containLabel: true },
    xAxis: { type: 'category', data: data.map(d => d.month) },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [
      { name: '收入', type: 'bar', data: data.map(d => d.totalIncome), itemStyle: { color: '#10b981' } },
      { name: '支出', type: 'bar', data: data.map(d => d.totalExpense), itemStyle: { color: '#ef4444' } },
      { name: '净利润', type: 'line', smooth: true, data: data.map(d => d.netProfit), lineStyle: { color: '#6366f1' }, itemStyle: { color: '#6366f1' } }
    ]
  })
}

const renderPieChart = (data) => {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)

  const incomeColors = ['#10b981','#34d399','#6ee7b7','#a7f3d0','#059669','#047857']
  const expenseColors = ['#ef4444','#f87171','#fca5a5','#fecaca','#dc2626','#b91c1c']

  const incomeData = data
    .filter(d => (d.recordType || d.record_type) === '收入')
    .map((d, i) => ({
      name: d.category,
      value: parseFloat(d.totalAmount),
      itemStyle: { color: incomeColors[i % incomeColors.length] },
      recordType: '收入'
    }))

  const expenseData = data
    .filter(d => (d.recordType || d.record_type) === '支出')
    .map((d, i) => ({
      name: d.category,
      value: parseFloat(d.totalAmount),
      itemStyle: { color: expenseColors[i % expenseColors.length] },
      recordType: '支出'
    }))

  if (incomeData.length === 0 && expenseData.length === 0) {
    pieChart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center',
        textStyle: { color: '#94a3b8', fontSize: 14 } },
      series: []
    })
    return
  }

  pieChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (p) => `${p.name}<br/>¥${parseFloat(p.value).toLocaleString('zh-CN', { minimumFractionDigits: 2 })} (${p.percent}%)`
    },
    legend: { orient: 'vertical', right: 4, top: 'middle', textStyle: { fontSize: 11 } },
    series: [
      {
        name: '收入分类', type: 'pie',
        radius: ['55%', '75%'],
        center: ['38%', '50%'],
        label: { show: false },
        data: incomeData,
        emphasis: { itemStyle: { shadowBlur: 8, shadowColor: 'rgba(16,185,129,0.4)' } }
      },
      {
        name: '支出分类', type: 'pie',
        radius: ['20%', '45%'],
        center: ['38%', '50%'],
        label: { show: false },
        data: expenseData,
        emphasis: { itemStyle: { shadowBlur: 8, shadowColor: 'rgba(239,68,68,0.4)' } }
      }
    ]
  })
}

const openAddDialog = () => {
  addForm.value = { recordDate: new Date().toISOString().slice(0, 10), recordType: '收入', category: '', amount: null, description: '', operator: '管理员' }
  addVisible.value = true
}

const handleAdd = async () => {
  await addFormRef.value.validate()
  adding.value = true
  try {
    const res = await addFinanceRecord(addForm.value)
    if (res.success) { ElMessage.success('录入成功'); addVisible.value = false; loadAll() }
    else ElMessage.error(res.message || '录入失败')
  } finally { adding.value = false }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
  const res = await deleteFinanceRecord(id)
  if (res.success) { ElMessage.success('删除成功'); loadAll() }
  else ElMessage.error('删除失败')
}

const syncRecharge = async () => {
  syncing.value = true
  try {
    const res = await syncRechargeToFinance()
    if (res.success) { ElMessage.success(res.message || '同步成功'); loadAll() }
    else ElMessage.error(res.message || '同步失败')
  } finally { syncing.value = false }
}

const handleResize = () => { barChart?.resize(); pieChart?.resize() }
onMounted(() => { loadAll(); window.addEventListener('resize', handleResize) })
onUnmounted(() => { window.removeEventListener('resize', handleResize); barChart?.dispose(); pieChart?.dispose() })
</script>

<style scoped>
.finance-page { max-width: 1400px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; margin-bottom: 1.5rem; flex-wrap: wrap; }
.page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.header-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.filter-card { margin-bottom: 1.5rem; border-radius: 12px; }
.responsive-summary { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }
.sum-card { background: var(--bg-white); border-radius: 12px; padding: 1.25rem; display: flex; gap: 1rem; align-items: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06); min-width: 0; }
.responsive-charts { display: grid; grid-template-columns: minmax(0, 1.25fr) minmax(0, 1fr); gap: 1.5rem; margin-bottom: 1.5rem; }
.chart-card, .table-card { border-radius: 12px; overflow: hidden; }
.chart-container { height: 320px; min-width: 0; }
:deep(.el-table .cell) { white-space: nowrap; }
:deep(.el-card__body) { min-width: 0; }
@media (max-width: 1200px) {
  .responsive-summary { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 900px) {
  .responsive-charts { grid-template-columns: 1fr; }
  .chart-container { height: 280px; }
}
@media (max-width: 640px) {
  .responsive-summary { grid-template-columns: 1fr; }
}
.sum-icon { width: 52px; height: 52px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 1.5rem; flex-shrink: 0; }
.sum-label { font-size: 0.75rem; color: var(--text-secondary); margin-bottom: 4px; }
.sum-value { font-size: 1.5rem; font-weight: 700; }
.sum-value.income { color: #10b981; } .sum-value.expense { color: #ef4444; } .sum-value.neutral { color: var(--text-primary); }
.charts-row { display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem; margin-bottom: 1.5rem; }
.chart-card { border-radius: 12px; }
.chart-title { font-size: 1rem; font-weight: 600; }
.chart-container { height: 300px; }
.table-card { border-radius: 12px; }
.table-header { display: flex; justify-content: space-between; align-items: center; }
.text-income { color: #10b981; font-weight: 600; }
.text-expense { color: #ef4444; font-weight: 600; }
@media (max-width: 1024px) { .summary-cards { grid-template-columns: 1fr 1fr; } .charts-row { grid-template-columns: 1fr; } }
</style>
