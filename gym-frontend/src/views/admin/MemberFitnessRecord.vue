<template>
  <div class="fitness-admin-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">会员健身档案</h1>
        <p class="page-subtitle">查看所有会员的最新体测数据与历史趋势</p>
      </div>
    </div>

    <el-card class="search-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="8">
          <el-input v-model="searchKey" placeholder="搜索会员姓名或账号" clearable @input="filterRecords">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadLatestRecords" :loading="loading">刷新数据</el-button>
        </el-col>
        <el-col :span="10" style="text-align:right">
          <span class="total-tip">共 <b>{{ filtered.length }}</b> 位会员有健身记录</span>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <template #header><span class="card-title">📊 会员最新体测数据</span></template>
      <el-table :data="filtered" stripe v-loading="loading" style="width:100%"
        row-key="memberAccount" table-layout="auto">
        <el-table-column prop="memberAccount" label="会员账号" min-width="140" />
        <el-table-column prop="memberName" label="姓名" min-width="100" />
        <el-table-column prop="recordDate" label="记录日期" min-width="120" />
        <el-table-column prop="weight" label="体重(kg)" min-width="100">
          <template #default="{ row }">
            <span>{{ row.weight ?? '--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bodyFatRate" label="体脂率(%)" min-width="110">
          <template #default="{ row }">
            <el-tag :type="fatTag(row.bodyFatRate)" size="small">{{ row.bodyFatRate ?? '--' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="muscleMass" label="肌肉量(kg)" min-width="110" />
        <el-table-column prop="bmi" label="BMI" min-width="90">
          <template #default="{ row }">
            <el-tag :type="bmiTag(row.bmi)" size="small">{{ row.bmi ?? '--' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="waistCircumference" label="腰围(cm)" min-width="100" />
        <el-table-column prop="notes" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row)">查看趋势</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" :title="`${detailMember?.memberName} 的健身数据趋势`" width="1000px" destroy-on-close>
      <div v-loading="detailLoading" class="detail-layout">
        <div class="detail-chart-block full-width-block">
          <div class="detail-chart-heading">体重变化趋势</div>
          <div ref="detailWeightRef" class="detail-chart"></div>
        </div>

        <div class="detail-chart-grid">
          <div class="detail-chart-block fat-chart-panel">
            <div class="detail-chart-heading accent-orange">体脂率趋势</div>
            <div class="detail-chart-subtitle">悬停曲线可查看具体体脂率数值</div>
            <div ref="detailFatRef" class="detail-chart compact-chart"></div>
          </div>
          <div class="detail-chart-block muscle-chart-panel">
            <div class="detail-chart-heading accent-green">肌肉量趋势</div>
            <div class="detail-chart-subtitle">悬停曲线可查看具体肌肉量数值</div>
            <div ref="detailMuscleRef" class="detail-chart compact-chart"></div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { Search } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getAllLatestFitnessRecords, getFitnessRecords } from '../../api/fitness'

const loading = ref(false)
const records = ref([])
const filtered = ref([])
const searchKey = ref('')
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailMember = ref(null)
const detailWeightRef = ref(null)
const detailFatRef = ref(null)
const detailMuscleRef = ref(null)
let detailWeightChart = null
let detailFatChart = null
let detailMuscleChart = null

const fatTag = (v) => {
  if (v == null) return 'info'
  return v < 15 ? 'warning' : v < 25 ? 'success' : 'danger'
}
const bmiTag = (v) => {
  if (v == null) return 'info'
  return v < 18.5 ? 'warning' : v < 24 ? 'success' : v < 28 ? 'warning' : 'danger'
}

const loadLatestRecords = async () => {
  loading.value = true
  try {
    const res = await getAllLatestFitnessRecords()
    if (res.success) {
      records.value = res.data || []
      filtered.value = [...records.value]
    }
  } finally { loading.value = false }
}

const filterRecords = () => {
  const key = searchKey.value.toLowerCase()
  filtered.value = key
    ? records.value.filter(r =>
        r.memberName?.toLowerCase().includes(key) ||
        r.memberAccount?.toLowerCase().includes(key))
    : [...records.value]
}

const chartRefs = {}
const setChartRef = (el, account) => { if (el) chartRefs[account] = el }

const renderMiniChart = (row) => {
  const el = chartRefs[row.memberAccount]
  if (!el || !row._history?.length) return
  const chart = echarts.init(el)
  const dates = row._history.map(r => r.recordDate)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['体重(kg)', '体脂率(%)'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', scale: true },
    series: [
      { name: '体重(kg)', type: 'line', smooth: true, data: row._history.map(r => r.weight), lineStyle: { color: '#6366f1' }, itemStyle: { color: '#6366f1' } },
      { name: '体脂率(%)', type: 'line', smooth: true, data: row._history.map(r => r.bodyFatRate), lineStyle: { color: '#f59e0b' }, itemStyle: { color: '#f59e0b' } }
    ]
  })
}

const disposeDetailCharts = () => {
  detailWeightChart?.dispose()
  detailFatChart?.dispose()
  detailMuscleChart?.dispose()
  detailWeightChart = null
  detailFatChart = null
  detailMuscleChart = null
}

const viewDetail = async (row) => {
  disposeDetailCharts()
  detailMember.value = row
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res = await getFitnessRecords(row.memberAccount)
    const data = res.data || []
    await nextTick()
    const dates = data.map(r => r.recordDate)

    if (detailWeightRef.value) {
      detailWeightChart = echarts.init(detailWeightRef.value)
      detailWeightChart.setOption({
        animation: false,
        tooltip: { trigger: 'axis' },
        grid: { left: '4%', right: '4%', bottom: '8%', top: 12, containLabel: true },
        xAxis: { type: 'category', data: dates, boundaryGap: false },
        yAxis: { type: 'value', scale: true },
        series: [{ name: '体重', type: 'line', smooth: true, data: data.map(r => r.weight), areaStyle: {}, lineStyle: { color: '#6366f1', width: 3 }, itemStyle: { color: '#6366f1' } }]
      })
    }

    if (detailFatRef.value) {
      detailFatChart = echarts.init(detailFatRef.value)
      detailFatChart.setOption({
        animation: false,
        tooltip: { trigger: 'axis' },
        grid: { left: '6%', right: '6%', bottom: '10%', top: 12, containLabel: true },
        xAxis: { type: 'category', data: dates, boundaryGap: false },
        yAxis: { type: 'value', scale: true },
        series: [{ name: '体脂率(%)', type: 'line', smooth: true, data: data.map(r => r.bodyFatRate), lineStyle: { color: '#f59e0b', width: 3 }, itemStyle: { color: '#f59e0b' } }]
      })
    }

    if (detailMuscleRef.value) {
      detailMuscleChart = echarts.init(detailMuscleRef.value)
      detailMuscleChart.setOption({
        animation: false,
        tooltip: { trigger: 'axis' },
        grid: { left: '6%', right: '6%', bottom: '10%', top: 12, containLabel: true },
        xAxis: { type: 'category', data: dates, boundaryGap: false },
        yAxis: { type: 'value', scale: true },
        series: [{ name: '肌肉量(kg)', type: 'line', smooth: true, data: data.map(r => r.muscleMass), lineStyle: { color: '#10b981', width: 3 }, itemStyle: { color: '#10b981' } }]
      })
    }
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => loadLatestRecords())
onUnmounted(() => disposeDetailCharts())
</script>

<style scoped>
.fitness-admin-page { max-width: 1400px; margin: 0 auto; }
.page-header { margin-bottom: 1.5rem; }
.page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.search-card { margin-bottom: 1.5rem; border-radius: 12px; }
.table-card { border-radius: 12px; overflow: hidden; }
.card-title { font-size: 1rem; font-weight: 600; }
.total-tip { color: var(--text-secondary); font-size: 0.875rem; }
.expand-area { padding: 16px 20px; }
.no-history { color: var(--text-secondary); text-align: center; padding: 16px; }
.history-charts { width: 100%; overflow-x: auto; }
.mini-chart { height: 220px; min-width: 640px; }
.detail-layout { width: 100%; }
.detail-chart-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; margin-top: 16px; }
.detail-chart-block { width: 100%; border-radius: 14px; padding: 12px; box-sizing: border-box; }
.full-width-block { background: #f8fafc; border: 1px solid rgba(148, 163, 184, 0.24); }
.fat-chart-panel { background: linear-gradient(180deg, rgba(245,158,11,0.10) 0%, rgba(245,158,11,0.03) 100%); border: 1px solid rgba(245,158,11,0.28); }
.muscle-chart-panel { background: linear-gradient(180deg, rgba(16,185,129,0.10) 0%, rgba(16,185,129,0.03) 100%); border: 1px solid rgba(16,185,129,0.28); }
.detail-chart-heading { font-size: 14px; font-weight: 600; color: var(--text-primary); margin-bottom: 6px; padding-left: 4px; }
.detail-chart-subtitle { font-size: 12px; color: var(--text-secondary); margin-bottom: 8px; padding-left: 4px; }
.accent-orange { color: #d97706; }
.accent-green { color: #059669; }
.detail-chart { height: 280px; width: 100%; }
.compact-chart { height: 240px; }
:deep(.el-table .cell) { white-space: nowrap; }
:deep(.el-dialog__body) { overflow-x: hidden; }
@media (max-width: 992px) {
  .mini-chart { min-width: 520px; }
  .detail-chart-grid { grid-template-columns: 1fr; }
  .detail-chart { height: 260px; }
  .compact-chart { height: 220px; }
}
@media (max-width: 768px) {
  .expand-area { padding: 12px; }
  .mini-chart { min-width: 460px; height: 200px; }
}
</style>
