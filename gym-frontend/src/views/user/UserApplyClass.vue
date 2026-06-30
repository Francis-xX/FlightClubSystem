<template>
  <div class="apply-class">
    <div class="page-header">
      <h1>课程报名</h1>
      <p>选择您感兴趣的课程并报名参加</p>
    </div>

    <div class="filter-section custom-card">
      <el-input
        v-model="searchQuery"
        placeholder="搜索课程名称..."
        :prefix-icon="Search"
        class="search-input"
        clearable
      />
    </div>

    <template v-if="loading">
      <div class="classes-grid skeleton-grid">
        <div v-for="item in 6" :key="`apply-skeleton-${item}`" class="class-card custom-card skeleton-class-card">
          <el-skeleton animated>
            <template #template>
              <div class="class-skeleton-content">
                <div class="class-skeleton-header">
                  <el-skeleton-item variant="h3" style="width: 48%" />
                  <el-skeleton-item variant="text" style="width: 62%" />
                </div>
                <div class="class-skeleton-info">
                  <el-skeleton-item variant="text" style="width: 72%" />
                  <el-skeleton-item variant="text" style="width: 56%" />
                </div>
                <div class="class-skeleton-panel">
                  <el-skeleton-item variant="text" style="width: 32%" />
                  <el-skeleton-item variant="text" style="width: 66%" />
                  <el-skeleton-item variant="text" style="width: 44%" />
                </div>
                <div class="class-skeleton-desc">
                  <el-skeleton-item variant="text" style="width: 100%" />
                  <el-skeleton-item variant="text" style="width: 88%" />
                </div>
                <el-skeleton-item variant="button" style="width: 100%; height: 40px" />
              </div>
            </template>
          </el-skeleton>
        </div>
      </div>
    </template>
    <template v-else>
      <div class="classes-grid">
        <div
          v-for="classItem in filteredClasses"
          :key="classItem.classId"
          class="class-card custom-card"
        >
          <div class="class-header">
            <div>
              <h3 class="class-name">{{ classItem.className }}</h3>
              <div class="coach-identity">
                <span>教练：{{ classItem.classTeacher || classItem.coach || '未指定' }}</span>
                <el-tag v-if="classItem.coachCertified" type="success" size="small">{{ classItem.coachCertificationDisplay }}</el-tag>
                <el-tag v-else type="info" size="small">教练暂未认证</el-tag>
              </div>
            </div>
          </div>

          <div class="class-info">
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <span>时间：{{ classItem.classTime || '待定' }}</span>
            </div>
            <div class="info-item" v-if="classItem.classCapacity">
              <el-icon><User /></el-icon>
              <span>容量：{{ classItem.classEnrolled || 0 }}/{{ classItem.classCapacity }}人</span>
            </div>
          </div>

          <div class="coach-cert-panel">
            <div class="cert-panel-label">教练资质</div>
            <div class="cert-panel-value">{{ classItem.coachCertificationDisplay || '教练暂未认证' }}</div>
            <div v-if="classItem.coachCertifiedLevel" class="cert-panel-sub">认证等级：{{ classItem.coachCertifiedLevel }}</div>
          </div>

          <div class="class-description" v-if="classItem.classDescription">
            <p>{{ classItem.classDescription }}</p>
          </div>

          <el-button
            type="primary"
            class="apply-btn"
            @click="applyForClass(classItem)"
            :disabled="isApplied(classItem.classId)"
          >
            <el-icon><Check /></el-icon>
            {{ isApplied(classItem.classId) ? '已报名' : '立即报名' }}
          </el-button>
        </div>
      </div>
    </template>

    <el-empty v-if="filteredClasses.length === 0 && !loading" description="暂无可报名课程" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, User, Clock, Check } from '@element-plus/icons-vue'
import { getAllClasses, getMemberClassOrders, applyForClass as applyForClassAPI } from '@/api/class'

const searchQuery = ref('')
const classes = ref([])
const appliedClassIds = ref([])
const loading = ref(false)

const filteredClasses = computed(() => {
  return classes.value.filter(item => item.className.toLowerCase().includes(searchQuery.value.toLowerCase()))
})

const isApplied = (classId) => appliedClassIds.value.includes(classId)

const loadClasses = async () => {
  try {
    loading.value = true
    const classesRes = await getAllClasses()
    if (classesRes.success && classesRes.data) {
      classes.value = classesRes.data
    }

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const memberAccount = userInfo.memberAccount

    if (memberAccount) {
      const ordersRes = await getMemberClassOrders(memberAccount)
      if (ordersRes.success && ordersRes.data) {
        appliedClassIds.value = ordersRes.data.map(order => order.classId)
      }
    }
  } catch (error) {
    console.error('加载课程失败:', error)
    ElMessage.error('加载课程失败')
  } finally {
    loading.value = false
  }
}

const applyForClass = async (classItem) => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const memberAccount = userInfo.memberAccount

    if (!memberAccount) {
      ElMessage.warning('请先登录')
      return
    }

    await ElMessageBox.confirm(
      `确定要报名《${classItem.className}》吗？`,
      '确认报名',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const res = await applyForClassAPI({
      memberAccount: memberAccount,
      classId: classItem.classId
    })

    if (res.success) {
      appliedClassIds.value.push(classItem.classId)
      ElMessage.success('报名成功！')
    } else {
      ElMessage.error(res.message || '报名失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('报名失败:', error)
      ElMessage.error('报名失败')
    }
  }
}

onMounted(() => {
  loadClasses()
})
</script>

<style scoped>
.apply-class { max-width: 1400px; margin: 0 auto; }
.page-header { margin-bottom: 2rem; }
.page-header h1 { margin: 0 0 0.5rem 0; font-size: 2rem; font-weight: 700; }
.page-header p { margin: 0; color: var(--text-secondary); font-size: 1.125rem; }
.filter-section { display: flex; gap: 1rem; padding: 1.5rem; margin-bottom: 2rem; }
.search-input { flex: 1; max-width: 400px; }
.classes-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 1.5rem; }
.class-card { padding: 1.5rem; transition: all var(--transition-base); }
.class-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-lg); }
.class-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; padding-bottom: 1rem; border-bottom: 2px solid var(--border-color); }
.class-name { margin: 0 0 0.6rem 0; font-size: 1.25rem; font-weight: 600; }
.coach-identity { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; color: var(--text-secondary); font-size: 0.95rem; }
.class-info { margin-bottom: 1rem; }
.info-item { display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.75rem; color: var(--text-secondary); font-size: 0.875rem; }
.coach-cert-panel { margin-bottom: 1rem; padding: 1rem; border-radius: var(--radius-md); background: linear-gradient(135deg, rgba(16, 185, 129, 0.08), rgba(59, 130, 246, 0.08)); border: 1px solid rgba(16, 185, 129, 0.2); }
.cert-panel-label { font-size: 0.8rem; color: var(--text-tertiary); margin-bottom: 0.35rem; }
.cert-panel-value { font-weight: 600; color: var(--text-primary); }
.cert-panel-sub { margin-top: 0.35rem; font-size: 0.85rem; color: var(--text-secondary); }
.class-description { margin-bottom: 1.5rem; padding: 1rem; background: var(--bg-secondary); border-radius: var(--radius-md); }
.class-description p { margin: 0; color: var(--text-secondary); font-size: 0.875rem; line-height: 1.6; }
.apply-btn { width: 100%; }
.skeleton-class-card { background: var(--bg-white, #fff); }
.class-skeleton-content, .class-skeleton-info, .class-skeleton-panel, .class-skeleton-desc { display: flex; flex-direction: column; }
.class-skeleton-content { gap: 1rem; }
.class-skeleton-header, .class-skeleton-info, .class-skeleton-panel, .class-skeleton-desc { gap: 0.75rem; }
@media (max-width: 768px) {
  .classes-grid { grid-template-columns: 1fr; }
  .filter-section { flex-direction: column; }
  .search-input { max-width: 100%; }
}
</style>
