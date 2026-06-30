<template>
  <div class="attendance-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">员工考勤管理</h1>
        <p class="page-subtitle">考勤记录查询 · 月度统计 · 出勤热力图</p>
      </div>
      <div class="header-actions">
        <el-button :icon="Download" @click="exportCSV" :loading="exporting">导出报表</el-button>
        <el-button type="primary" :icon="EditPen" @click="openEditDialog(null)">手动录入</el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="onTabChange">
      <el-tab-pane label="📋 全部打卡记录" name="records">
        <el-card class="filter-card" shadow="never">
          <el-row :gutter="16" align="middle">
            <el-col :span="6">
              <el-select v-model="filterAccount" placeholder="选择员工" clearable filterable style="width:100%" @change="loadRecords">
                <el-option v-for="emp in employeeList" :key="emp.employeeAccount" :label="`${emp.employeeName}（${emp.employeeAccount}）`" :value="emp.employeeAccount" />
              </el-select>
            </el-col>
            <el-col :span="9">
              <el-date-picker v-model="recordDateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width:100%" @change="loadRecords" />
            </el-col>
            <el-col :span="9">
              <el-button @click="setRecordPreset('week')" :type="recordPreset==='week'?'primary':'default'">本周</el-button>
              <el-button @click="setRecordPreset('month')" :type="recordPreset==='month'?'primary':'default'" style="margin-left:8px">本月</el-button>
              <el-button @click="setRecordPreset('all')" :type="recordPreset==='all'?'primary':'default'" style="margin-left:8px">全部</el-button>
            </el-col>
          </el-row>
        </el-card>

        <div class="stats-bar">
          <div class="stat-chip"><span class="stat-num">{{ pagination.total }}</span><span class="stat-label">条记录</span></div>
          <div class="stat-chip"><span class="stat-num present">{{ presentCount }}</span><span class="stat-label">已完成</span></div>
          <div class="stat-chip"><span class="stat-num absent">{{ incompleteCount }}</span><span class="stat-label">未完成打卡</span></div>
        </div>

        <el-card shadow="never" class="table-card">
          <el-table :data="recordsList" stripe style="width:100%" :row-class-name="rowClass">
            <el-table-column prop="attendanceId" label="ID" width="70" />
            <el-table-column label="员工" min-width="140">
              <template #default="{ row }">
                <div class="emp-cell">
                  <el-avatar :size="28" style="background:#6366f1;flex-shrink:0">{{ getInitial(row.employeeAccount) }}</el-avatar>
                  <div>
                    <div class="emp-name">{{ getEmpName(row.employeeAccount) }}</div>
                    <div class="emp-account">{{ row.employeeAccount }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="attendanceDate" label="日期" width="120" />
            <el-table-column label="上班打卡" width="120">
              <template #default="{ row }">
                <span v-if="row.checkInTime" class="time-tag check-in">{{ String(row.checkInTime).slice(11,19) }}</span>
                <el-tag v-else type="info" size="small">未打卡</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下班打卡" width="120">
              <template #default="{ row }">
                <span v-if="row.checkOutTime" class="time-tag check-out">{{ String(row.checkOutTime).slice(11,19) }}</span>
                <el-tag v-else type="warning" size="small">未打卡</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="工时" width="90">
              <template #default="{ row }">
                <span v-if="row.duration != null" class="work-hours">{{ (row.duration / 60).toFixed(1) }}h</span>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{ row }"><el-tag :type="statusType(row)" size="small">{{ statusLabel(row) }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="remarks" label="备注" min-width="130" show-overflow-tooltip />
            <el-table-column label="操作" fixed="right" width="140">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="openEditDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDelete(row.attendanceId)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-bar">
            <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[20, 50, 100]" layout="total, sizes, prev, pager, next" @change="loadRecords" />
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="📊 月度统计" name="stats">
        <el-card class="filter-card" shadow="never">
          <el-row :gutter="16" align="middle">
            <el-col :span="6"><el-date-picker v-model="statsMonth" type="month" placeholder="选择月份" value-format="YYYY-MM" style="width:100%" @change="loadMonthStats" /></el-col>
            <el-col :span="4"><el-button type="primary" @click="loadMonthStats">查询</el-button></el-col>
          </el-row>
        </el-card>

        <div class="stats-grid">
          <div v-for="item in monthStatsDisplay" :key="item.account" class="stats-employee-card">
            <div class="sec-avatar" :style="{ background: avatarColor(item.account) }">{{ getInitial(item.account) }}</div>
            <div class="sec-info">
              <div class="sec-name">{{ item.name }}</div>
              <div class="sec-account">{{ item.account }}</div>
            </div>
            <div class="sec-metrics">
              <div class="metric"><div class="metric-val present">{{ item.presentDays }}</div><div class="metric-lbl">出勤天</div></div>
              <div class="metric"><div class="metric-val absent">{{ item.absentDays }}</div><div class="metric-lbl">缺勤天</div></div>
              <div class="metric"><div class="metric-val hours">{{ item.totalHours }}h</div><div class="metric-lbl">总工时</div></div>
              <div class="metric"><div class="metric-val rate" :style="{ color: rateColor(item.attendanceRate) }">{{ item.attendanceRate }}%</div><div class="metric-lbl">出勤率</div></div>
            </div>
            <el-progress :percentage="Number(item.attendanceRate)" :color="rateColor(item.attendanceRate)" :stroke-width="6" class="rate-bar" :show-text="false" />
          </div>
          <div v-if="!loadingStats && monthStatsDisplay.length === 0" class="empty-stats"><el-empty description="暂无统计数据" /></div>
        </div>

        <el-card shadow="never" class="chart-card" v-if="monthStatsDisplay.length > 0 && hasAttendanceRateData">
          <template #header><span class="chart-title">📈 员工出勤率对比（{{ statsMonth }}）</span></template>
          <div ref="rateChartRef" class="chart-container"></div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="🗓️ 出勤热力图" name="heatmap">
        <el-card class="filter-card" shadow="never">
          <el-row :gutter="16" align="middle">
            <el-col :span="6">
              <el-select v-model="heatmapAccount" placeholder="选择员工" filterable style="width:100%" @change="loadHeatmapData">
                <el-option v-for="emp in employeeList" :key="emp.employeeAccount" :label="`${emp.employeeName}（${emp.employeeAccount}）`" :value="emp.employeeAccount" />
              </el-select>
            </el-col>
            <el-col :span="4"><el-date-picker v-model="heatmapYear" type="year" placeholder="选择年份" value-format="YYYY" style="width:100%" @change="loadHeatmapData" /></el-col>
            <el-col :span="4"><el-button type="primary" @click="loadHeatmapData" :loading="loadingHeatmap">生成图表</el-button></el-col>
          </el-row>
        </el-card>

        <el-card shadow="never" class="heatmap-card">
          <template #header><span class="chart-title">{{ heatmapAccount ? getEmpName(heatmapAccount) : '请选择员工' }} — {{ heatmapYear }} 年出勤热力图</span></template>
          <div v-if="!heatmapAccount" class="heatmap-placeholder"><el-empty description="请先选择员工并点击生成图表" /></div>
          <div v-else ref="heatmapRef" class="heatmap-container"></div>
          <div v-if="loadingHeatmap" class="heatmap-skeleton-wrap">
            <el-skeleton animated>
              <template #template>
                <div class="heatmap-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 40%" />
                  <el-skeleton-item variant="text" style="width: 100%; height: 180px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="editVisible" :title="editForm.attendanceId ? '编辑考勤记录' : '手动录入考勤'" width="500px" destroy-on-close>
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="员工" prop="employeeAccount">
          <el-select v-model="editForm.employeeAccount" placeholder="选择员工" filterable style="width:100%">
            <el-option v-for="emp in employeeList" :key="emp.employeeAccount" :label="`${emp.employeeName}（${emp.employeeAccount}）`" :value="emp.employeeAccount" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="attendanceDate"><el-date-picker v-model="editForm.attendanceDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="上班时间"><el-time-picker v-model="editForm.checkInTime" placeholder="上班打卡时间" format="HH:mm:ss" value-format="HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="下班时间"><el-time-picker v-model="editForm.checkOutTime" placeholder="下班打卡时间" format="HH:mm:ss" value-format="HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="editForm.notes" type="textarea" :rows="2" placeholder="可选备注" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, EditPen } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getAttendanceByDateRange, getEmployeeAttendanceByDateRange, getAllMonthlyStats, createAttendance, updateAttendance, deleteAttendance } from '../../api/attendance'
import { getEmployeeList } from '../../api/employee'

const activeTab = ref('records')
const employeeList = ref([])
const employeeMap = ref({})
const loadingRecords = ref(false)
const recordsList = ref([])
const filterAccount = ref(null)
const recordDateRange = ref(null)
const recordPreset = ref('month')
const pagination = ref({ page: 1, size: 20, total: 0 })
const loadingStats = ref(false)
const statsMonth = ref(new Date().toISOString().slice(0, 7))
const monthStatsData = ref([])
const loadingHeatmap = ref(false)
const heatmapAccount = ref(null)
const heatmapYear = ref(String(new Date().getFullYear()))
const heatmapRef = ref(null)
let heatmapChart = null
const rateChartRef = ref(null)
let rateChart = null
const editVisible = ref(false)
const saving = ref(false)
const editFormRef = ref(null)
const editForm = ref(emptyForm())
const editRules = {
  employeeAccount: [{ required: true, message: '请选择员工', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}
const exporting = ref(false)

function emptyForm() {
  return { attendanceId: null, employeeAccount: null, attendanceDate: '', checkInTime: '', checkOutTime: '', notes: '' }
}
const getEmpName = (account) => employeeMap.value[account] || account
const getInitial = (account) => String(account).slice(-2)
const avatarColors = ['#6366f1', '#f59e0b', '#10b981', '#ef4444', '#3b82f6', '#8b5cf6', '#ec4899']
const avatarColor = (account) => avatarColors[Number(account) % avatarColors.length]
const rateColor = (rate) => {
  const r = Number(rate)
  if (r >= 90) return '#10b981'
  if (r >= 75) return '#f59e0b'
  return '#ef4444'
}
const statusLabel = (row) => {
  if (row.checkInTime && row.checkOutTime) return row.status || '正常'
  if (row.checkInTime && !row.checkOutTime) return '未下班打卡'
  if (!row.checkInTime && row.checkOutTime) return '未上班打卡'
  return '缺勤'
}
const statusType = (row) => {
  if (row.checkInTime && row.checkOutTime) return 'success'
  if (!row.checkInTime && !row.checkOutTime) return 'danger'
  return 'warning'
}
const rowClass = ({ row }) => (!row.checkInTime && !row.checkOutTime ? 'row-absent' : '')

const getRecordDateRange = () => {
  if (recordDateRange.value && recordDateRange.value[0]) {
    return { startDate: recordDateRange.value[0], endDate: recordDateRange.value[1] }
  }
  const now = new Date()
  const formatLocalDate = (date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  if (recordPreset.value === 'week') {
    const day = now.getDay() || 7
    const mon = new Date(now)
    mon.setHours(0, 0, 0, 0)
    mon.setDate(now.getDate() - day + 1)
    return { startDate: formatLocalDate(mon), endDate: formatLocalDate(now) }
  }
  if (recordPreset.value === 'month') {
    return { startDate: `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-01`, endDate: formatLocalDate(now) }
  }
  return { startDate: '2020-01-01', endDate: '2099-12-31' }
}
const setRecordPreset = (p) => {
  recordPreset.value = p
  recordDateRange.value = null
  pagination.value.page = 1
  loadRecords()
}

const loadEmployees = async () => {
  try {
    const res = await getEmployeeList()
    if (res.success) {
      employeeList.value = res.data || []
      const map = {}
      employeeList.value.forEach((e) => { map[e.employeeAccount] = e.employeeName })
      employeeMap.value = map
    }
  } catch (e) {
    console.error(e)
  }
}

const loadRecords = async () => {
  loadingRecords.value = true
  try {
    const { startDate, endDate } = getRecordDateRange()
    const res = filterAccount.value
      ? await getEmployeeAttendanceByDateRange(filterAccount.value, startDate, endDate)
      : await getAttendanceByDateRange(startDate, endDate)
    const data = Array.isArray(res?.data) ? res.data : []
    pagination.value.total = data.length
    const maxPage = Math.max(1, Math.ceil(data.length / pagination.value.size))
    if (pagination.value.page > maxPage) pagination.value.page = 1
    const start = (pagination.value.page - 1) * pagination.value.size
    recordsList.value = data.slice(start, start + pagination.value.size)
  } catch (e) {
    ElMessage.error('加载考勤记录失败')
  } finally {
    loadingRecords.value = false
  }
}

const loadMonthStats = async () => {
  loadingStats.value = true
  try {
    const [year, month] = statsMonth.value.split('-')
    const res = await getAllMonthlyStats(year, month)
    monthStatsData.value = res.data || []
    await nextTick()
    renderRateChart()
  } catch (e) {
    ElMessage.error('加载月度统计失败')
  } finally {
    loadingStats.value = false
  }
}

const loadHeatmapData = async () => {
  if (!heatmapAccount.value) {
    ElMessage.warning('请先选择员工')
    return
  }
  loadingHeatmap.value = true
  try {
    const year = heatmapYear.value
    const res = await getEmployeeAttendanceByDateRange(heatmapAccount.value, `${year}-01-01`, `${year}-12-31`)
    await nextTick()
    renderHeatmap(res.data || [], year)
  } catch (e) {
    ElMessage.error('加载热力图数据失败')
  } finally {
    loadingHeatmap.value = false
  }
}

const presentCount = computed(() => recordsList.value.filter((r) => r.checkInTime && r.checkOutTime).length)
const incompleteCount = computed(() => recordsList.value.filter((r) => !r.checkInTime || !r.checkOutTime).length)
const monthStatsDisplay = computed(() => monthStatsData.value.map((item) => ({ account: item.employeeAccount, name: item.employeeName || getEmpName(item.employeeAccount), presentDays: Number(item.presentDays ?? item.normalDays ?? 0), absentDays: Number(item.absentDays ?? 0), totalHours: Number(item.totalHours ?? item.totalWorkHours ?? 0).toFixed(1), attendanceRate: Number(item.attendanceRate ?? 0).toFixed(1) })))
const hasAttendanceRateData = computed(() => monthStatsDisplay.value.some((item) => Number(item.presentDays) > 0 || Number(item.absentDays) > 0 || Number(item.totalHours) > 0))

const renderRateChart = () => {
  if (!rateChartRef.value || !hasAttendanceRateData.value) {
    rateChart?.clear()
    return
  }
  if (!rateChart) rateChart = echarts.init(rateChartRef.value)
  const names = monthStatsDisplay.value.map((i) => i.name || i.account)
  const rates = monthStatsDisplay.value.map((i) => Number(i.attendanceRate))
  const colors = rates.map((r) => rateColor(r))
  rateChart.setOption({ tooltip: { trigger: 'axis', formatter: (p) => `${p[0].name}<br/>出勤率: ${p[0].value}%` }, grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true }, xAxis: { type: 'category', data: names, axisLabel: { rotate: 25 } }, yAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' } }, series: [{ type: 'bar', data: rates, barMaxWidth: 48, itemStyle: { color: (params) => colors[params.dataIndex], borderRadius: [6, 6, 0, 0] }, label: { show: true, position: 'top', formatter: '{c}%' } }] })
}

const renderHeatmap = (records, year) => {
  if (!heatmapRef.value) return
  if (!heatmapChart) heatmapChart = echarts.init(heatmapRef.value)
  const dateMap = {}
  records.forEach((r) => {
    if (r.attendanceDate) dateMap[r.attendanceDate] = r.checkInTime && r.checkOutTime ? 1 : 0.5
  })
  const data = Object.entries(dateMap).map(([date, val]) => [date, val])
  heatmapChart.setOption({ tooltip: { trigger: 'item', formatter: (p) => `${p.value[0]}<br/>${p.value[1] === 1 ? '✅ 正常出勤' : p.value[1] === 0.5 ? '⚠️ 打卡不完整' : '❌ 缺勤'}` }, visualMap: { min: 0, max: 1, pieces: [{ value: 0, label: '缺勤', color: '#e5e7eb' }, { value: 0.5, label: '不完整', color: '#fde68a' }, { value: 1, label: '正常', color: '#10b981' }], orient: 'horizontal', left: 'center', top: 0 }, calendar: { top: 80, left: 40, right: 10, cellSize: ['auto', 18], range: year, itemStyle: { borderWidth: 0.5, borderColor: '#e5e7eb' }, yearLabel: { show: false }, monthLabel: { nameMap: 'ZH' }, dayLabel: { nameMap: 'ZH', firstDay: 1 } }, series: [{ type: 'heatmap', coordinateSystem: 'calendar', data }] })
}

const openEditDialog = (row) => {
  editForm.value = row ? { attendanceId: row.attendanceId, employeeAccount: row.employeeAccount, attendanceDate: row.attendanceDate, checkInTime: row.checkInTime ? String(row.checkInTime).slice(11, 19) : '', checkOutTime: row.checkOutTime ? String(row.checkOutTime).slice(11, 19) : '', notes: row.remarks || row.notes || '' } : emptyForm()
  editVisible.value = true
}

const buildDateTime = (date, time) => {
  if (!date || !time) return null
  const t = time.length === 5 ? time + ':00' : time
  return `${date} ${t}`
}

const handleSave = async () => {
  await editFormRef.value.validate()
  saving.value = true
  try {
    const date = editForm.value.attendanceDate
    const payload = { employeeAccount: editForm.value.employeeAccount, attendanceDate: date, checkInTime: buildDateTime(date, editForm.value.checkInTime), checkOutTime: buildDateTime(date, editForm.value.checkOutTime), remarks: editForm.value.notes }
    const res = editForm.value.attendanceId ? await updateAttendance(editForm.value.attendanceId, payload) : await createAttendance(payload)
    if (res && res.success !== false) {
      ElMessage.success(editForm.value.attendanceId ? '更新成功' : '录入成功')
      editVisible.value = false
      await Promise.all([loadRecords(), loadMonthStats()])
      if (activeTab.value === 'heatmap' && heatmapAccount.value === payload.employeeAccount) await loadHeatmapData()
    } else {
      ElMessage.error(res?.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('操作失败，请重试')
  } finally {
    saving.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该考勤记录？', '提示', { type: 'warning' })
    const res = await deleteAttendance(id)
    if (res && res.success !== false) {
      ElMessage.success('删除成功')
      await Promise.all([loadRecords(), loadMonthStats()])
      if (activeTab.value === 'heatmap' && heatmapAccount.value) await loadHeatmapData()
    } else {
      ElMessage.error(res?.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

const exportCSV = async () => {
  exporting.value = true
  try {
    const { startDate, endDate } = getRecordDateRange()
    const res = filterAccount.value ? await getEmployeeAttendanceByDateRange(filterAccount.value, startDate, endDate) : await getAttendanceByDateRange(startDate, endDate)
    const rows = res.data || []
    const header = ['ID', '员工账号', '姓名', '日期', '上班打卡', '下班打卡', '工时(h)', '状态', '备注']
    const lines = [header.join(',')]
    rows.forEach((r) => {
      lines.push([r.attendanceId, r.employeeAccount, getEmpName(r.employeeAccount), r.attendanceDate, r.checkInTime || '', r.checkOutTime || '', r.duration != null ? (r.duration / 60).toFixed(1) : '', statusLabel(r), r.remarks || ''].join(','))
    })
    const blob = new Blob(['\uFEFF' + lines.join('\n')], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `考勤报表_${startDate}_${endDate}.csv`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

const onTabChange = (tab) => {
  if (tab === 'stats') loadMonthStats()
  if (tab === 'heatmap' && heatmapAccount.value) loadHeatmapData()
}
const handleResize = () => {
  rateChart?.resize()
  heatmapChart?.resize()
}

onMounted(async () => {
  await loadEmployees()
  await Promise.all([loadRecords(), loadMonthStats()])
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  rateChart?.dispose()
  heatmapChart?.dispose()
})
</script>

<style scoped>
.attendance-page { max-width: 1400px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; margin-bottom: 1.5rem; flex-wrap: wrap; }
.page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.header-actions { display: flex; gap: 8px; }
.main-tabs { margin-top: 0; }
.filter-card { margin-bottom: 1rem; border-radius: 10px; }
.stats-bar { display: flex; gap: 12px; margin-bottom: 1rem; flex-wrap: wrap; }
.stat-chip { background: var(--bg-white); border-radius: 8px; padding: 8px 18px; display: flex; align-items: baseline; gap: 6px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.stat-num { font-size: 1.5rem; font-weight: 700; color: var(--text-primary); }
.stat-num.present { color: #10b981; }
.stat-num.absent { color: #ef4444; }
.stat-label { font-size: 0.8rem; color: var(--text-secondary); }
.table-card { border-radius: 10px; }
.emp-cell { display: flex; align-items: center; gap: 8px; }
.emp-name { font-size: 0.875rem; font-weight: 600; color: var(--text-primary); line-height: 1.2; }
.emp-account { font-size: 0.75rem; color: var(--text-secondary); }
.time-tag { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.8rem; font-weight: 600; }
.time-tag.check-in { background: #d1fae5; color: #065f46; }
.time-tag.check-out { background: #dbeafe; color: #1e3a8a; }
.work-hours { color: #6366f1; font-weight: 600; }
.text-muted { color: var(--text-secondary); }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
:deep(.row-absent td) { background: #fff5f5 !important; }
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; min-height: 80px; }
.stats-employee-card { background: var(--bg-white); border-radius: 12px; padding: 1.1rem 1.25rem; box-shadow: 0 2px 10px rgba(0,0,0,0.06); display: flex; flex-direction: column; gap: 10px; }
.sec-avatar { width: 42px; height: 42px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-weight: 700; font-size: 0.95rem; flex-shrink: 0; }
.sec-info { display: flex; flex-direction: column; gap: 2px; }
.sec-name { font-weight: 700; font-size: 1rem; color: var(--text-primary); }
.sec-account { font-size: 0.75rem; color: var(--text-secondary); }
.sec-metrics { display: flex; gap: 16px; }
.metric { text-align: center; }
.metric-val { font-size: 1.35rem; font-weight: 700; }
.metric-val.present { color: #10b981; }
.metric-val.absent { color: #ef4444; }
.metric-val.hours { color: #6366f1; }
.metric-val.rate { color: #f59e0b; }
.metric-lbl { font-size: 0.7rem; color: var(--text-secondary); margin-top: 2px; }
.rate-bar { margin-top: 4px; }
.empty-stats { grid-column: 1 / -1; display: flex; justify-content: center; padding: 40px 0; }
.chart-card { border-radius: 10px; margin-bottom: 1.5rem; }
.chart-title { font-size: 1rem; font-weight: 600; }
.chart-container { height: 320px; }
.heatmap-card { border-radius: 10px; }
.heatmap-container { height: 220px; }
.heatmap-placeholder { display: flex; justify-content: center; padding: 40px 0; }
@media (max-width: 768px) {
  .stats-grid { grid-template-columns: 1fr; }
  .chart-container { height: 260px; }
  .heatmap-container { height: 180px; }
}
</style>
