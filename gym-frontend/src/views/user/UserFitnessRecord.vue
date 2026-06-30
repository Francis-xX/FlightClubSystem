<template>
  <div class="fitness-page">
    <div class="page-header modern-header">
      <div class="header-left">
        <h1 class="page-title">我的健身档案</h1>
        <p class="page-subtitle">记录每一步进步，见证蜕变的力量</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" class="add-btn" @click="openAddDialog">
          添加记录
        </el-button>
      </div>
    </div>

    <!-- 最新数据卡片 -->
    <div class="latest-cards" v-if="records.length > 0">
      <div class="stat-card" v-for="stat in latestStats" :key="stat.key">
        <div class="stat-icon" :style="{ background: stat.color }">
          <span>{{ stat.emoji }}</span>
        </div>
        <div class="stat-body">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}<span class="stat-unit">{{ stat.unit }}</span></div>
          <div class="stat-change" :class="stat.trendClass">{{ stat.change }}</div>
        </div>
      </div>
    </div>

    <div class="charts-stack" v-if="records.length >= 2">
      <el-card class="chart-card weight-panel">
        <template #header>
          <div class="chart-header-block">
            <span class="chart-title accent-blue">📉 体重变化趋势</span>
            <span class="chart-subtitle">观察体重波动与阶段变化</span>
          </div>
        </template>
        <div ref="weightChartRef" class="chart-container"></div>
      </el-card>

      <div class="dual-chart-grid">
        <el-card class="chart-card fat-panel">
          <template #header>
            <div class="chart-header-block">
              <span class="chart-title accent-orange">🔥 体脂率趋势</span>
              <span class="chart-subtitle">悬停曲线查看具体体脂率数值</span>
            </div>
          </template>
          <div ref="fatChartRef" class="chart-container compact-chart"></div>
        </el-card>

        <el-card class="chart-card muscle-panel">
          <template #header>
            <div class="chart-header-block">
              <span class="chart-title accent-green">💪 肌肉量趋势</span>
              <span class="chart-subtitle">悬停曲线查看具体肌肉量数值</span>
            </div>
          </template>
          <div ref="muscleChartRef" class="chart-container compact-chart"></div>
        </el-card>
      </div>
    </div>

    <!-- 无数据提示 -->
    <el-card v-if="records.length === 0 && !loading" class="empty-card">
      <el-empty description="还没有健身记录，添加第一条记录开始追踪您的健身进度吧！">
        <el-button type="primary" @click="openAddDialog">立即添加</el-button>
      </el-empty>
    </el-card>

    <!-- 记录列表 -->
    <el-card class="records-card" v-if="records.length > 0">
      <template #header>
        <div class="card-header">
          <span class="chart-title">📋 历史记录</span>
          <span class="records-count">共 {{ records.length }} 条</span>
        </div>
      </template>
      <el-table :data="recordsDesc" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="recordDate" label="日期" width="120" />
        <el-table-column prop="weight" label="体重(kg)" width="100" />
        <el-table-column prop="bodyFatRate" label="体脂率(%)" width="110" />
        <el-table-column prop="muscleMass" label="肌肉量(kg)" width="110" />
        <el-table-column prop="bmi" label="BMI" width="90" />
        <el-table-column prop="waistCircumference" label="腰围(cm)" width="100" />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.recordId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑健身记录' : '添加健身记录'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="记录日期" prop="recordDate">
              <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)" prop="weight">
              <el-input-number v-model="form.weight" :min="20" :max="300" :precision="1" style="width:100%" @change="autoCalcBmi" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体脂率(%)">
              <el-input-number v-model="form.bodyFatRate" :min="1" :max="70" :precision="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="肌肉量(kg)">
              <el-input-number v-model="form.muscleMass" :min="1" :max="200" :precision="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="BMI">
              <el-input-number v-model="form.bmi" :min="10" :max="60" :precision="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="腰围(cm)">
              <el-input-number v-model="form.waistCircumference" :min="40" :max="200" :precision="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="今天的训练感受、饮食情况等" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">{{ isEdit ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useAuthStore } from '../../store/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { getFitnessRecords, addFitnessRecord, updateFitnessRecord, deleteFitnessRecord } from '../../api/fitness'

const authStore = useAuthStore()
const memberAccount = computed(() => authStore.userInfo?.memberAccount || '')
const memberHeight = computed(() => authStore.userInfo?.memberHeight || null)

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const weightChartRef = ref(null)
const fatChartRef = ref(null)
const muscleChartRef = ref(null)
let weightChart = null
let fatChart = null
let muscleChart = null

const form = ref({
  recordDate: '', weight: null, bodyFatRate: null, muscleMass: null,
  bmi: null, waistCircumference: null, notes: ''
})
const rules = {
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  weight: [{ required: true, message: '请输入体重', trigger: 'blur' }]
}

const recordsDesc = computed(() => [...records.value].reverse())

const latestStats = computed(() => {
  if (!records.value.length) return []
  const latest = records.value[records.value.length - 1]
  const prev = records.value.length >= 2 ? records.value[records.value.length - 2] : null
  const diff = (c, p) => {
    if (c == null || p == null) return ''
    const d = (parseFloat(c) - parseFloat(p)).toFixed(1)
    return d > 0 ? `↑ ${d}` : d < 0 ? `↓ ${Math.abs(d)}` : '持平'
  }
  const cls = (c, p, lowerBetter = true) => {
    if (c == null || p == null) return ''
    const d = parseFloat(c) - parseFloat(p)
    if (d === 0) return 'neutral'
    return (lowerBetter ? d < 0 : d > 0) ? 'good' : 'bad'
  }
  return [
    { key: 'weight', label: '体重', emoji: '⚖️', color: '#6366f1', value: latest.weight ?? '--', unit: 'kg', change: diff(latest.weight, prev?.weight), trendClass: cls(latest.weight, prev?.weight) },
    { key: 'fat', label: '体脂率', emoji: '🔥', color: '#f59e0b', value: latest.bodyFatRate ?? '--', unit: '%', change: diff(latest.bodyFatRate, prev?.bodyFatRate), trendClass: cls(latest.bodyFatRate, prev?.bodyFatRate) },
    { key: 'muscle', label: '肌肉量', emoji: '💪', color: '#10b981', value: latest.muscleMass ?? '--', unit: 'kg', change: diff(latest.muscleMass, prev?.muscleMass), trendClass: cls(latest.muscleMass, prev?.muscleMass, false) },
    { key: 'bmi', label: 'BMI', emoji: '📊', color: '#3b82f6', value: latest.bmi ?? '--', unit: '', change: diff(latest.bmi, prev?.bmi), trendClass: cls(latest.bmi, prev?.bmi) },
  ]
})

const autoCalcBmi = (val) => {
  if (val && memberHeight.value) {
    const h = parseFloat(memberHeight.value) / 100
    form.value.bmi = parseFloat((val / (h * h)).toFixed(1))
  }
}

const loadRecords = async () => {
  if (!memberAccount.value) return
  loading.value = true
  try {
    const res = await getFitnessRecords(memberAccount.value)
    if (res.success) {
      records.value = res.data || []
      nextTick(() => renderCharts())
    }
  } finally { loading.value = false }
}

const renderCharts = () => {
  const dates = records.value.map(r => r.recordDate)
  if (weightChartRef.value) {
    if (!weightChart) weightChart = echarts.init(weightChartRef.value)
    weightChart.setOption({
      animation: false,
      tooltip: { trigger: 'axis' },
      grid: { left: '4%', right: '4%', bottom: '8%', top: 12, containLabel: true },
      xAxis: { type: 'category', data: dates, boundaryGap: false },
      yAxis: { type: 'value', name: 'kg', scale: true },
      series: [{ name: '体重', type: 'line', smooth: true, data: records.value.map(r => r.weight),
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [{ offset: 0, color: 'rgba(99,102,241,0.24)' }, { offset: 1, color: 'rgba(99,102,241,0.02)' }] } },
        lineStyle: { color: '#6366f1', width: 3 }, itemStyle: { color: '#6366f1' } }]
    })
  }
  if (fatChartRef.value) {
    if (!fatChart) fatChart = echarts.init(fatChartRef.value)
    fatChart.setOption({
      animation: false,
      tooltip: { trigger: 'axis' },
      grid: { left: '6%', right: '6%', bottom: '10%', top: 12, containLabel: true },
      xAxis: { type: 'category', data: dates, boundaryGap: false },
      yAxis: { type: 'value', name: '%', scale: true },
      series: [{ name: '体脂率(%)', type: 'line', smooth: true, data: records.value.map(r => r.bodyFatRate), lineStyle: { color: '#f59e0b', width: 3 }, itemStyle: { color: '#f59e0b' }, areaStyle: { color: 'rgba(245,158,11,0.10)' } }]
    })
  }
  if (muscleChartRef.value) {
    if (!muscleChart) muscleChart = echarts.init(muscleChartRef.value)
    muscleChart.setOption({
      animation: false,
      tooltip: { trigger: 'axis' },
      grid: { left: '6%', right: '6%', bottom: '10%', top: 12, containLabel: true },
      xAxis: { type: 'category', data: dates, boundaryGap: false },
      yAxis: { type: 'value', name: 'kg', scale: true },
      series: [{ name: '肌肉量(kg)', type: 'line', smooth: true, data: records.value.map(r => r.muscleMass), lineStyle: { color: '#10b981', width: 3 }, itemStyle: { color: '#10b981' }, areaStyle: { color: 'rgba(16,185,129,0.10)' } }]
    })
  }
}

const openAddDialog = () => {
  isEdit.value = false
  form.value = { recordDate: new Date().toISOString().slice(0, 10), weight: null, bodyFatRate: null, muscleMass: null, bmi: null, waistCircumference: null, notes: '' }
  dialogVisible.value = true
}
const openEditDialog = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      ...form.value,
      memberAccount: memberAccount.value,
      weight: form.value.weight === '' ? null : form.value.weight,
      bodyFatRate: form.value.bodyFatRate === '' ? null : form.value.bodyFatRate,
      muscleMass: form.value.muscleMass === '' ? null : form.value.muscleMass,
      bmi: form.value.bmi === '' ? null : form.value.bmi,
      waistCircumference: form.value.waistCircumference === '' ? null : form.value.waistCircumference,
      notes: form.value.notes || null
    }
    const res = isEdit.value
      ? await updateFitnessRecord(form.value.recordId, payload)
      : await addFitnessRecord(payload)
    if (res.success) {
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      dialogVisible.value = false
      loadRecords()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error(e?.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (recordId) => {
  await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
  const res = await deleteFitnessRecord(recordId)
  if (res.success) { ElMessage.success('删除成功'); loadRecords() }
  else ElMessage.error('删除失败')
}

const handleResize = () => { weightChart?.resize(); fatChart?.resize(); muscleChart?.resize() }
onMounted(() => { loadRecords(); window.addEventListener('resize', handleResize) })
onUnmounted(() => { window.removeEventListener('resize', handleResize); weightChart?.dispose(); fatChart?.dispose(); muscleChart?.dispose() })
</script>

<style scoped>
.fitness-page { max-width: 1300px; margin: 0 auto; }
.page-header.modern-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; margin-bottom: 1.5rem; flex-wrap: wrap; }
.header-actions { display: flex; gap: 12px; flex-wrap: wrap; }
.add-btn { min-width: 120px; }
.page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.latest-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }
.stat-card { background: var(--bg-white); border-radius: 12px; padding: 1.25rem; display: flex; gap: 1rem; align-items: center; box-shadow: 0 2px 12px rgba(0,0,0,0.06); transition: transform 0.2s; }
.stat-card:hover { transform: translateY(-3px); }
.stat-icon { width: 52px; height: 52px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 1.5rem; flex-shrink: 0; }
.stat-label { font-size: 0.75rem; color: var(--text-secondary); margin-bottom: 0.25rem; }
.stat-value { font-size: 1.5rem; font-weight: 700; color: var(--text-primary); }
.stat-unit { font-size: 0.75rem; font-weight: 400; margin-left: 2px; color: var(--text-secondary); }
.stat-change { font-size: 0.75rem; margin-top: 0.25rem; }
.stat-change.good { color: #10b981; }
.stat-change.bad { color: #ef4444; }
.stat-change.neutral { color: var(--text-secondary); }
.charts-stack { display: flex; flex-direction: column; gap: 1.5rem; margin-bottom: 1.5rem; }
.dual-chart-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1.5rem; }
.chart-card { border-radius: 14px; overflow: hidden; }
.weight-panel { background: linear-gradient(180deg, rgba(99,102,241,0.08) 0%, rgba(99,102,241,0.02) 100%); border: 1px solid rgba(99,102,241,0.18); }
.fat-panel { background: linear-gradient(180deg, rgba(245,158,11,0.10) 0%, rgba(245,158,11,0.03) 100%); border: 1px solid rgba(245,158,11,0.22); }
.muscle-panel { background: linear-gradient(180deg, rgba(16,185,129,0.10) 0%, rgba(16,185,129,0.03) 100%); border: 1px solid rgba(16,185,129,0.22); }
.chart-header-block { display: flex; flex-direction: column; gap: 4px; }
.chart-title { font-size: 1rem; font-weight: 600; }
.chart-subtitle { font-size: 12px; color: var(--text-secondary); }
.accent-blue { color: #4f46e5; }
.accent-orange { color: #d97706; }
.accent-green { color: #059669; }
.chart-container { height: 300px; }
.compact-chart { height: 240px; }
.empty-card { border-radius: 12px; margin-bottom: 1.5rem; }
.records-card { border-radius: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.records-count { font-size: 0.875rem; color: var(--text-secondary); }
@media (max-width: 900px) {
  .dual-chart-grid { grid-template-columns: 1fr; }
}
@media (max-width: 768px) { .latest-cards { grid-template-columns: 1fr 1fr; } .chart-container { height: 260px; } .compact-chart { height: 220px; } }
</style>

