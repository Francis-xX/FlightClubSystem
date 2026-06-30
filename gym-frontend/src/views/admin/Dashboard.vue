<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card stat-primary">
          <div class="stat-content"><div class="stat-icon"><el-icon :size="40"><UserFilled /></el-icon></div><div class="stat-info"><div class="stat-label">俱乐部总人数</div><div class="stat-value">{{ statistics.humanTotal }} 人</div></div></div>
          <div class="stat-footer"><router-link to="/admin/members">查看详情 →</router-link></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card stat-warning">
          <div class="stat-content"><div class="stat-icon"><el-icon :size="40"><Avatar /></el-icon></div><div class="stat-info"><div class="stat-label">员工人数</div><div class="stat-value">{{ statistics.employeeTotal }} 人</div></div></div>
          <div class="stat-footer"><router-link to="/admin/employees">查看详情 →</router-link></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card stat-success">
          <div class="stat-content"><div class="stat-icon"><el-icon :size="40"><User /></el-icon></div><div class="stat-info"><div class="stat-label">会员人数</div><div class="stat-value">{{ statistics.memberTotal }} 人</div></div></div>
          <div class="stat-footer"><router-link to="/admin/members">查看详情 →</router-link></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card stat-danger">
          <div class="stat-content"><div class="stat-icon"><el-icon :size="40"><Basketball /></el-icon></div><div class="stat-info"><div class="stat-label">器材数</div><div class="stat-value">{{ statistics.equipmentTotal }} 件</div></div></div>
          <div class="stat-footer"><router-link to="/admin/equipment">查看详情 →</router-link></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card stat-review-alert">
          <div class="stat-content"><div class="stat-icon"><el-icon :size="40"><Warning /></el-icon></div><div class="stat-info"><div class="stat-label">课程差评预警</div><div class="stat-value">{{ statistics.lowScoreAlerts?.length || 0 }} 条</div></div></div>
          <div class="stat-footer"><router-link to="/admin/class-reviews">查看详情 →</router-link></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="expiring-card" v-if="statistics.expiringMembersCount > 0">
      <div class="expiring-content">
        <div class="expiring-info"><el-icon :size="24" color="#e6a23c"><Warning /></el-icon><div><h3>会员卡到期提醒</h3><p>有 {{ statistics.expiringMembersCount }} 名会员卡即将到期，请及时联系相关会员进行续费提醒</p></div></div>
        <el-button type="warning" @click="goToExpiring">查看详情</el-button>
      </div>
    </el-card>

    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :md="12"><el-card class="chart-card"><template #header><div class="card-header"><span>会员增长趋势</span></div></template><div ref="memberTrendChart" class="chart-container"></div></el-card></el-col>
      <el-col :xs="24" :md="12"><el-card class="chart-card"><template #header><div class="card-header"><span>器材状态分布</span></div></template><div ref="equipmentStatusChart" class="chart-container"></div></el-card></el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :md="12"><el-card class="chart-card"><template #header><div class="card-header"><span>会员卡类型分布</span></div></template><div ref="memberCardTypeChart" class="chart-container"></div></el-card></el-col>
      <el-col :xs="24" :md="12"><el-card class="chart-card"><template #header><div class="card-header"><span>课程报名情况</span></div></template><div ref="classEnrollmentChart" class="chart-container"></div></el-card></el-col>
    </el-row>

    <el-card class="quick-actions-card">
      <template #header><div class="card-header"><span>快捷操作</span></div></template>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6"><div class="quick-action" @click="router.push('/admin/members/add')"><el-icon :size="40" color="#409eff"><UserFilled /></el-icon><div>添加会员</div></div></el-col>
        <el-col :xs="12" :sm="6"><div class="quick-action" @click="router.push('/admin/employees/add')"><el-icon :size="40" color="#e6a23c"><Avatar /></el-icon><div>添加员工</div></div></el-col>
        <el-col :xs="12" :sm="6"><div class="quick-action" @click="router.push('/admin/classes/add')"><el-icon :size="40" color="#67c23a"><Calendar /></el-icon><div>添加课程</div></div></el-col>
        <el-col :xs="12" :sm="6"><div class="quick-action" @click="router.push('/admin/class-reviews')"><el-icon :size="40" color="#f59e0b"><Warning /></el-icon><div>评价分析</div></div></el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getStatistics } from '../../api/admin'
import * as echarts from 'echarts'
import { UserFilled, Avatar, User, Basketball, Warning, Calendar } from '@element-plus/icons-vue'

const router = useRouter()
const statistics = ref({ humanTotal: 0, employeeTotal: 0, memberTotal: 0, equipmentTotal: 0, expiringMembersCount: 0, lowScoreAlerts: [] })
const memberTrendChart = ref(null)
const equipmentStatusChart = ref(null)
const memberCardTypeChart = ref(null)
const classEnrollmentChart = ref(null)

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.success) statistics.value = { ...statistics.value, ...res.data }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const initMemberTrendChart = () => {
  const chart = echarts.init(memberTrendChart.value)
  chart.setOption({ tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }, xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'], axisLine: { lineStyle: { color: '#999' } } }, yAxis: { type: 'value', axisLine: { lineStyle: { color: '#999' } }, splitLine: { lineStyle: { type: 'dashed' } } }, series: [{ name: '新增会员', type: 'line', smooth: true, data: [12, 18, 25, 32, 28, 35, 42], itemStyle: { color: '#409eff' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.3)' }, { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }]) } }] })
  window.addEventListener('resize', () => chart.resize())
}

const initEquipmentStatusChart = () => {
  const chart = echarts.init(equipmentStatusChart.value)
  chart.setOption({ tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }, xAxis: { type: 'category', data: ['拳击手套', '沙袋', '护具', '擂台'], axisLine: { lineStyle: { color: '#999' } } }, yAxis: { type: 'value', axisLine: { lineStyle: { color: '#999' } }, splitLine: { lineStyle: { type: 'dashed' } } }, series: [{ name: '正常', type: 'bar', data: [20, 15, 18, 4], itemStyle: { color: '#67c23a' } }, { name: '维修', type: 'bar', data: [2, 1, 0, 0], itemStyle: { color: '#e6a23c' } }] })
  window.addEventListener('resize', () => chart.resize())
}

const initMemberCardTypeChart = () => {
  const chart = echarts.init(memberCardTypeChart.value)
  chart.setOption({ tooltip: { trigger: 'item' }, legend: { bottom: '0%' }, series: [{ type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false, data: [{ value: 35, name: '月卡' }, { value: 28, name: '季卡' }, { value: 18, name: '年卡' }, { value: 12, name: '私教卡' }] }] })
  window.addEventListener('resize', () => chart.resize())
}

const initClassEnrollmentChart = () => {
  const chart = echarts.init(classEnrollmentChart.value)
  chart.setOption({ tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }, xAxis: { type: 'category', data: ['拳击基础', '体能训练', '燃脂搏击', '力量进阶'] }, yAxis: { type: 'value' }, series: [{ type: 'bar', data: [42, 35, 27, 18], itemStyle: { color: '#409eff', borderRadius: [8, 8, 0, 0] } }] })
  window.addEventListener('resize', () => chart.resize())
}

const goToExpiring = () => router.push('/admin/members/expiring')

onMounted(async () => {
  await loadStatistics()
  await nextTick()
  initMemberTrendChart()
  initEquipmentStatusChart()
  initMemberCardTypeChart()
  initClassEnrollmentChart()
})
</script>

<style scoped>
.dashboard{padding-bottom:8px}.stats-row,.charts-row{margin-bottom:20px}.stat-card{border-radius:16px;overflow:hidden}.stat-content{display:flex;align-items:center;gap:16px}.stat-icon{width:64px;height:64px;border-radius:18px;display:flex;align-items:center;justify-content:center;background:rgba(255,255,255,.16);color:#fff}.stat-info{color:#fff}.stat-label{font-size:14px;opacity:.9}.stat-value{font-size:24px;font-weight:700;margin-top:6px}.stat-footer{margin-top:16px}.stat-footer a{color:inherit;text-decoration:none;opacity:.9}.stat-primary{background:linear-gradient(135deg,#2563eb,#60a5fa)}.stat-warning{background:linear-gradient(135deg,#d97706,#f59e0b)}.stat-success{background:linear-gradient(135deg,#059669,#34d399)}.stat-danger{background:linear-gradient(135deg,#dc2626,#fb7185)}.stat-review-alert{background:linear-gradient(135deg,#7c2d12,#f97316)}.expiring-card,.chart-card,.quick-actions-card{border-radius:16px}.expiring-card{margin-bottom:20px}.expiring-content{display:flex;align-items:center;justify-content:space-between;gap:16px}.expiring-info{display:flex;align-items:flex-start;gap:12px}.expiring-info h3{margin:0 0 4px}.expiring-info p{margin:0;color:var(--text-secondary)}.chart-container{height:320px}.card-header{font-weight:700}.quick-action{padding:20px;border-radius:14px;background:rgba(148,163,184,.08);text-align:center;cursor:pointer;transition:.2s}.quick-action:hover{transform:translateY(-2px);background:rgba(59,130,246,.08)}@media (max-width:768px){.expiring-content{flex-direction:column;align-items:flex-start}}
</style>
