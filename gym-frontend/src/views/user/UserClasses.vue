<template>
  <div class="user-classes">
    <div class="page-header">
      <h1>我的课程</h1>
      <p>查看已报名课程，并在课程完成后提交评分与文字评价</p>
    </div>

    <div class="stats-cards">
      <template v-if="loading">
        <div v-for="item in 4" :key="`stats-skeleton-${item}`" class="stat-card custom-card stat-skeleton-card">
          <el-skeleton animated>
            <template #template>
              <div class="stat-skeleton-content">
                <el-skeleton-item variant="circle" style="width: 40px; height: 40px" />
                <div class="stat-skeleton-info">
                  <el-skeleton-item variant="h3" style="width: 72px; height: 28px" />
                  <el-skeleton-item variant="text" style="width: 96px" />
                </div>
              </div>
            </template>
          </el-skeleton>
        </div>
      </template>
      <template v-else>
        <div class="stat-card custom-card gradient-primary">
          <el-icon :size="40"><Calendar /></el-icon>
          <div class="stat-info"><h3>{{ myClasses.length }}</h3><p>已报名课程</p></div>
        </div>
        <div class="stat-card custom-card gradient-success">
          <el-icon :size="40"><Clock /></el-icon>
          <div class="stat-info"><h3>{{ upcomingClasses }}</h3><p>即将开始</p></div>
        </div>
        <div class="stat-card custom-card gradient-warning">
          <el-icon :size="40"><TrophyBase /></el-icon>
          <div class="stat-info"><h3>{{ completedClasses }}</h3><p>已完成</p></div>
        </div>
        <div class="stat-card custom-card gradient-review">
          <el-icon :size="40"><StarFilled /></el-icon>
          <div class="stat-info"><h3>{{ reviewedClasses }}</h3><p>已评价课程</p></div>
        </div>
      </template>
    </div>

    <div class="classes-section custom-card">
      <div class="section-header">
        <h2>课程列表</h2>
        <el-radio-group v-model="filterStatus" :disabled="loading">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button label="upcoming">即将开始</el-radio-button>
          <el-radio-button label="completed">已完成</el-radio-button>
        </el-radio-group>
      </div>

      <template v-if="loading">
        <div class="table-skeleton-list">
          <div v-for="item in 5" :key="`class-skeleton-${item}`" class="table-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="table-skeleton-content">
                  <div class="table-skeleton-main">
                    <el-skeleton-item variant="text" style="width: 40%" />
                    <el-skeleton-item variant="text" style="width: 22%" />
                  </div>
                  <el-skeleton-item variant="text" style="width: 18%" />
                  <el-skeleton-item variant="button" style="width: 88px; height: 32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table :data="filteredMyClasses" style="width: 100%">
          <el-table-column prop="className" label="课程名称" min-width="150">
            <template #default="{ row }">
              <div class="class-name-cell">
                <strong>{{ row.className }}</strong>
                <el-tag :type="getStatusTag(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
                <el-tag v-if="row.reviewed" type="warning" size="small">已评价</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="classTeacher" label="教练" width="220">
            <template #default="{ row }">
              <div class="coach-cell">
                <div>{{ row.classTeacher }}</div>
                <el-tag v-if="row.coachCertificationDisplay" :type="row.coachCertified ? 'success' : 'info'" size="small">
                  {{ row.coachCertificationDisplay }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="classTime" label="上课时间" min-width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 'pending' || !row.status" type="danger" size="small" @click="cancelClass(row)">取消报名</el-button>
              <el-button v-else-if="row.status === 'completed' && !row.reviewed" type="warning" size="small" @click="openReviewDialog(row)">去评价</el-button>
              <el-tag v-else type="success" size="small">{{ row.reviewed ? '评价完成' : getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="filteredMyClasses.length === 0" description="暂无课程">
          <el-button type="primary" @click="router.push('/user/apply-class')">去报名课程</el-button>
        </el-empty>
      </template>
    </div>

    <div class="review-history custom-card">
      <div class="section-header history-header">
        <div>
          <h2>我的课程评价</h2>
          <p class="section-desc">回顾你的课程体验反馈</p>
        </div>
      </div>
      <template v-if="reviewLoading">
        <div class="review-skeleton-grid">
          <div v-for="item in 3" :key="`review-skeleton-${item}`" class="review-card">
            <el-skeleton animated>
              <template #template>
                <div class="review-skeleton-content">
                  <div class="review-skeleton-header">
                    <div class="review-skeleton-title">
                      <el-skeleton-item variant="h3" style="width: 160px" />
                      <el-skeleton-item variant="text" style="width: 220px" />
                    </div>
                    <el-skeleton-item variant="text" style="width: 100px" />
                  </div>
                  <el-skeleton-item variant="text" style="width: 100%" />
                  <el-skeleton-item variant="text" style="width: 85%" />
                  <el-skeleton-item variant="text" style="width: 45%" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <div v-if="reviewList.length" class="review-grid">
          <div v-for="review in reviewList" :key="review.reviewId" class="review-card">
            <div class="review-card-top">
              <div>
                <h3>{{ review.className }}</h3>
                <p>{{ review.coachName || '未指定教练' }} · {{ review.classTime || '时间待定' }}</p>
              </div>
              <el-rate :model-value="review.rating" disabled />
            </div>
            <p class="review-content">{{ review.reviewContent || '该评价未填写文字内容' }}</p>
            <div class="review-meta">评价时间：{{ formatDateTime(review.createdAt) }}</div>
          </div>
        </div>
        <el-empty v-else description="还没有课程评价记录" />
      </template>
    </div>

    <el-dialog v-model="reviewDialogVisible" title="课程评价" width="520px">
      <div class="review-target">
        <h3>{{ currentReviewClass.className }}</h3>
        <p>{{ currentReviewClass.classTeacher }} · {{ currentReviewClass.classTime }}</p>
      </div>
      <el-form label-position="top">
        <el-form-item label="课程评分"><el-rate v-model="reviewForm.rating" :max="5" show-score /></el-form-item>
        <el-form-item label="文字评价">
          <el-input v-model="reviewForm.reviewContent" type="textarea" :rows="5" maxlength="300" show-word-limit placeholder="写下你的上课感受" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingReview" @click="submitReviewAction">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Clock, TrophyBase, StarFilled } from '@element-plus/icons-vue'
import { getMemberClassOrders, getMemberClassStats, cancelClassOrder, submitClassReview, getMemberClassReviews } from '@/api/class'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const authStore = useAuthStore()
const filterStatus = ref('all')
const myClasses = ref([])
const loading = ref(false)
const reviewLoading = ref(false)
const submittingReview = ref(false)
const reviewDialogVisible = ref(false)
const reviewList = ref([])
const stats = ref({ total: 0, pending: 0, completed: 0, reviewed: 0 })
const currentReviewClass = ref({})
const reviewForm = ref({ rating: 5, reviewContent: '' })

const memberAccount = computed(() => authStore.user?.memberAccount || authStore.userInfo?.memberAccount || JSON.parse(localStorage.getItem('userInfo') || '{}').memberAccount)
const upcomingClasses = computed(() => stats.value.pending || 0)
const completedClasses = computed(() => stats.value.completed || 0)
const reviewedClasses = computed(() => stats.value.reviewed || 0)
const filteredMyClasses = computed(() => filterStatus.value === 'all' ? myClasses.value : filterStatus.value === 'upcoming' ? myClasses.value.filter(c => c.status === 'pending' || !c.status) : myClasses.value.filter(c => c.status === 'completed'))

const getStatusTag = (status) => status === 'completed' ? 'info' : (status === 'pending' || !status) ? 'success' : 'warning'
const getStatusText = (status) => status === 'completed' ? '已完成' : (status === 'pending' || !status) ? '即将开始' : status === 'cancelled' ? '已取消' : status
const formatDateTime = (value) => value ? String(value).replace('T', ' ').slice(0, 19) : '未知'

const loadMyClasses = async () => {
  try {
    loading.value = true
    if (!memberAccount.value) return ElMessage.warning('请先登录')
    const [ordersRes, statsRes] = await Promise.all([getMemberClassOrders(memberAccount.value), getMemberClassStats(memberAccount.value)])
    myClasses.value = (ordersRes.success && ordersRes.data ? ordersRes.data : []).map(order => ({
      orderId: order.orderId,
      classId: order.classId,
      className: order.className,
      classTeacher: order.classTeacher || order.coach || '未指定',
      classTime: order.classTime || '待定',
      status: order.status || 'pending',
      completedAt: order.completedAt,
      orderDate: order.orderDate,
      reviewed: !!order.reviewed,
      coachCertificationDisplay: order.coachCertificationDisplay || (order.coachCertified ? '教练已认证' : '教练暂未认证'),
      coachCertified: !!order.coachCertified
    }))
    if (statsRes.success && statsRes.data) stats.value = statsRes.data
  } catch (error) {
    console.error('加载课程失败:', error)
    ElMessage.error('加载课程失败')
  } finally {
    loading.value = false
  }
}

const loadReviewHistory = async () => {
  try {
    reviewLoading.value = true
    if (!memberAccount.value) return
    const res = await getMemberClassReviews(memberAccount.value)
    if (res.success) reviewList.value = res.data || []
  } catch (error) {
    console.error('加载评价记录失败:', error)
    ElMessage.error('加载评价记录失败')
  } finally {
    reviewLoading.value = false
  }
}

const openReviewDialog = (classItem) => {
  currentReviewClass.value = classItem
  reviewForm.value = { rating: 5, reviewContent: '' }
  reviewDialogVisible.value = true
}

const submitReviewAction = async () => {
  if (!reviewForm.value.rating) return ElMessage.warning('请先给课程打分')
  try {
    submittingReview.value = true
    const res = await submitClassReview(currentReviewClass.value.orderId, reviewForm.value)
    if (!res.success) return ElMessage.error(res.message || '提交评价失败')
    ElMessage.success('评价提交成功，感谢你的反馈')
    reviewDialogVisible.value = false
    await Promise.all([loadMyClasses(), loadReviewHistory()])
  } catch (error) {
    console.error('提交评价失败:', error)
    ElMessage.error('提交评价失败')
  } finally {
    submittingReview.value = false
  }
}

const cancelClass = async (classItem) => {
  try {
    await ElMessageBox.confirm(`确定要取消《${classItem.className}》的报名吗？`, '确认取消', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    const res = await cancelClassOrder(classItem.orderId)
    if (res.success) {
      ElMessage.success('取消成功')
      await loadMyClasses()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error('取消失败')
    }
  }
}

onMounted(async () => {
  await Promise.all([loadMyClasses(), loadReviewHistory()])
})
</script>

<style scoped>
.user-classes{max-width:1400px;margin:0 auto}.page-header{margin-bottom:2rem}.page-header h1{margin:0 0 .5rem;font-size:2rem;font-weight:700}.page-header p,.section-desc{margin:0;color:var(--text-secondary);font-size:1rem}.stats-cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(250px,1fr));gap:1.5rem;margin-bottom:2rem}.stat-card{padding:1.5rem;color:#fff;display:flex;align-items:center;gap:1.5rem}.gradient-review{background:linear-gradient(135deg,#4f46e5,#0ea5e9)}.stat-info h3{margin:0 0 .25rem;font-size:2rem;font-weight:700}.stat-info p{margin:0;font-size:.875rem;opacity:.9}.classes-section,.review-history{padding:1.5rem;margin-bottom:2rem}.section-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:1.5rem}.section-header h2{margin:0;font-size:1.25rem;font-weight:600}.class-name-cell,.action-group{display:flex;align-items:center;gap:.5rem;flex-wrap:wrap}.coach-cell{display:flex;flex-direction:column;gap:6px}.review-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:1rem}.review-card{padding:1rem;border:1px solid var(--border-color);border-radius:14px;background:var(--bg-white,#fff);color:var(--text-primary)}.review-card-top{display:flex;justify-content:space-between;align-items:flex-start;gap:1rem;margin-bottom:.75rem}.review-card h3{margin:0 0 .25rem;font-size:1rem;color:var(--text-primary)}.review-card p{margin:0;color:var(--text-secondary)}.review-content{line-height:1.7;margin:.75rem 0;color:var(--text-primary)!important}.review-meta{font-size:.875rem;color:var(--text-secondary)}.review-target{padding:1rem;margin-bottom:1rem;border-radius:12px;background:rgba(245,158,11,.08);border:1px solid rgba(245,158,11,.18)}.review-target h3{margin:0 0 .25rem}.review-target p{margin:0;color:var(--text-secondary)}.stat-skeleton-card{background:var(--bg-white,#fff);color:var(--text-primary)}.stat-skeleton-content{display:flex;align-items:center;gap:1rem}.stat-skeleton-info{display:flex;flex-direction:column;gap:.75rem;flex:1}.table-skeleton-list{display:flex;flex-direction:column;gap:1rem}.table-skeleton-row{padding:1rem 0;border-bottom:1px solid var(--border-color)}.table-skeleton-row:last-child{border-bottom:none;padding-bottom:0}.table-skeleton-content{display:grid;grid-template-columns:minmax(0,2fr) minmax(120px,1fr) 88px;gap:1rem;align-items:center}.table-skeleton-main{display:flex;flex-direction:column;gap:.75rem}.review-skeleton-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:1rem}.review-skeleton-content{display:flex;flex-direction:column;gap:.875rem}.review-skeleton-header{display:flex;justify-content:space-between;gap:1rem;align-items:flex-start}.review-skeleton-title{display:flex;flex-direction:column;gap:.75rem;flex:1}@media (max-width:768px){.stats-cards{grid-template-columns:1fr}.section-header,.review-card-top,.review-skeleton-header{flex-direction:column;align-items:flex-start;gap:1rem}.table-skeleton-content{grid-template-columns:1fr}}
</style>
