<template>
  <div class="class-review-analytics">
    <div class="page-header">
      <div>
        <h1>课程评价分析</h1>
        <p>查看教练评分排行榜与差评预警，为排课调整提供依据</p>
      </div>
      <el-button type="primary" @click="loadData" :loading="loading">刷新数据</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card rank-card">
        <span class="summary-label">上榜教练数</span>
        <strong>{{ rankingList.length }}</strong>
      </div>
      <div class="summary-card review-card">
        <span class="summary-label">总评价数</span>
        <strong>{{ totalReviews }}</strong>
      </div>
      <div class="summary-card warn-card">
        <span class="summary-label">差评预警数</span>
        <strong>{{ alerts.length }}</strong>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="14">
        <el-card class="panel-card" v-loading="loading">
          <template #header><div class="card-header"><span>教练评分排行榜</span></div></template>
          <el-table :data="rankingList" style="width:100%">
            <el-table-column label="排名" width="80">
              <template #default="{ $index }">
                <el-tag :type="$index < 3 ? 'warning' : 'info'">#{{ $index + 1 }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="coachName" label="教练" min-width="140" />
            <el-table-column prop="averageRating" label="平均评分" width="120">
              <template #default="{ row }">
                <span class="rating-value">{{ row.averageRating }}</span>
              </template>
            </el-table-column>
            <el-table-column label="星级" min-width="160">
              <template #default="{ row }">
                <el-rate :model-value="Number(row.averageRating || 0)" disabled allow-half />
              </template>
            </el-table-column>
            <el-table-column prop="reviewCount" label="评价数" width="100" />
            <el-table-column prop="lowScoreCount" label="低分数" width="100" />
          </el-table>
          <el-empty v-if="!rankingList.length" description="暂无教练评分数据" />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="10">
        <el-card class="panel-card" v-loading="loading">
          <template #header><div class="card-header"><span>差评预警</span></div></template>
          <div v-if="alerts.length" class="alert-list">
            <div v-for="item in alerts" :key="item.reviewId" class="alert-item">
              <div class="alert-top">
                <strong>{{ item.className }}</strong>
                <el-tag type="danger">{{ item.rating }} 星</el-tag>
              </div>
              <div class="alert-meta">教练：{{ item.coachName }} ｜ 会员：{{ item.memberName || item.memberAccount }}</div>
              <p class="alert-content">{{ item.reviewContent || '未填写文字评价' }}</p>
              <div class="alert-time">{{ formatDateTime(item.createdAt) }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无差评预警" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCoachRanking, getLowScoreAlerts } from '@/api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const rankingList = ref([])
const alerts = ref([])
const totalReviews = computed(() => rankingList.value.reduce((sum, item) => sum + Number(item.reviewCount || 0), 0))

const formatDateTime = (value) => value ? String(value).replace('T', ' ').slice(0, 19) : '未知'

const loadData = async () => {
  try {
    loading.value = true
    const [rankingRes, alertsRes] = await Promise.all([getCoachRanking(), getLowScoreAlerts(2)])
    rankingList.value = rankingRes.success ? (rankingRes.data || []) : []
    alerts.value = alertsRes.success ? (alertsRes.data || []) : []
  } catch (error) {
    console.error('加载课程评价分析失败:', error)
    ElMessage.error('加载课程评价分析失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.class-review-analytics{max-width:1400px;margin:0 auto}.page-header{display:flex;justify-content:space-between;align-items:flex-start;gap:1rem;margin-bottom:1.5rem}.page-header h1{margin:0 0 .5rem;font-size:1.9rem}.page-header p{margin:0;color:var(--text-secondary)}.summary-grid{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:1rem;margin-bottom:1.5rem}.summary-card{padding:1.25rem 1.4rem;border-radius:16px;color:#fff;display:flex;flex-direction:column;gap:.35rem}.rank-card{background:linear-gradient(135deg,#0f766e,#14b8a6)}.review-card{background:linear-gradient(135deg,#4338ca,#818cf8)}.warn-card{background:linear-gradient(135deg,#b91c1c,#f97316)}.summary-label{font-size:.95rem;opacity:.9}.summary-card strong{font-size:2rem}.panel-card{border-radius:16px}.card-header{font-weight:700}.rating-value{font-weight:700;color:#f59e0b}.alert-list{display:flex;flex-direction:column;gap:1rem}.alert-item{padding:1rem;border-radius:14px;background:rgba(248,113,113,.08);border:1px solid rgba(248,113,113,.18)}.alert-top{display:flex;justify-content:space-between;align-items:center;gap:.75rem}.alert-meta,.alert-time{font-size:.875rem;color:var(--text-secondary);margin-top:.35rem}.alert-content{margin:.75rem 0 0;line-height:1.65;color:var(--text-primary)}@media (max-width:768px){.summary-grid{grid-template-columns:1fr}.page-header{flex-direction:column}}
</style>
