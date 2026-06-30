<template>
  <div class="user-profile">
    <div class="profile-container">
      <!-- 左侧：个人卡片 -->
      <div class="profile-card custom-card">
        <div class="avatar-section">
          <el-avatar :size="120" class="user-avatar">
            <el-icon :size="60"><User /></el-icon>
          </el-avatar>
          <h2 class="user-name">{{ memberInfo.memberName }}</h2>
          <el-tag type="primary">会员</el-tag>
          <p class="join-date">入会于 {{ formatDate(memberInfo.cardBeginDate) }}</p>
        </div>

        <div class="stats-section">
          <div class="stat-item">
            <h3>{{ memberInfo.cardClass || '未办卡' }}</h3>
            <p>会员卡类型</p>
          </div>
          <div class="stat-item">
            <h3>{{ memberInfo.memberHeight || 0 }}</h3>
            <p>身高(cm)</p>
          </div>
          <div class="stat-item">
            <h3>{{ memberInfo.memberWeight || 0 }}</h3>
            <p>体重(kg)</p>
          </div>
        </div>

        <el-button type="primary" class="edit-btn" @click="editMode = !editMode">
          <el-icon><Edit /></el-icon>
          {{ editMode ? '取消编辑' : '编辑资料' }}
        </el-button>
      </div>

      <!-- 右侧：详细信息 -->
      <div class="info-section">
        <!-- 会员信息 -->
        <div class="info-card custom-card">
          <h3 class="card-title">
            <el-icon><User /></el-icon>
            会员详细信息
          </h3>
          
          <el-form v-if="!editMode" label-width="120px" class="info-form">
            <el-form-item label="会员账号">
              <span class="info-value">{{ memberInfo.memberAccount }}</span>
            </el-form-item>
            <el-form-item label="姓名">
              <span class="info-value">{{ memberInfo.memberName }}</span>
            </el-form-item>
            <el-form-item label="性别">
              <span class="info-value">{{ memberInfo.memberGender }}</span>
            </el-form-item>
            <el-form-item label="年龄">
              <span class="info-value">{{ memberInfo.memberAge }}</span>
            </el-form-item>
            <el-form-item label="联系方式">
              <span class="info-value">{{ memberInfo.memberPhone }}</span>
            </el-form-item>
            <el-form-item label="身高">
              <span class="info-value">{{ memberInfo.memberHeight }} cm</span>
            </el-form-item>
            <el-form-item label="体重">
              <span class="info-value">{{ memberInfo.memberWeight }} kg</span>
            </el-form-item>
            <el-form-item label="办卡时间">
              <span class="info-value">{{ formatDate(memberInfo.cardBeginDate) }}</span>
            </el-form-item>
            <el-form-item label="会员卡类型">
              <span class="info-value">{{ memberInfo.cardClass || '未办卡' }}</span>
            </el-form-item>
            <el-form-item label="会员卡到期时间">
              <span class="info-value">
                {{ formatDate(memberInfo.cardExpireDate) }}
                <el-tag v-if="daysUntilExpiry <= 7 && daysUntilExpiry > 0" type="warning" size="small">即将到期</el-tag>
                <el-tag v-if="daysUntilExpiry <= 0" type="danger" size="small">已过期</el-tag>
              </span>
            </el-form-item>
          </el-form>

          <el-form v-else :model="editForm" label-width="120px" class="info-form">
            <el-form-item label="姓名">
              <el-input v-model="editForm.memberName" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="editForm.memberGender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="editForm.memberAge" :min="1" :max="120" />
            </el-form-item>
            <el-form-item label="联系方式">
              <el-input v-model="editForm.memberPhone" />
            </el-form-item>
            <el-form-item label="身高(cm)">
              <el-input-number v-model="editForm.memberHeight" :min="1" :max="300" />
            </el-form-item>
            <el-form-item label="体重(kg)">
              <el-input-number v-model="editForm.memberWeight" :min="1" :max="500" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存修改</el-button>
              <el-button @click="editMode = false">取消</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- BMI指标 -->
        <div v-if="bmi" class="info-card custom-card">
          <h3 class="card-title">
            <el-icon><TrendCharts /></el-icon>
            健康指标
          </h3>
          <div class="bmi-section">
            <h2 class="bmi-value">{{ bmi.toFixed(1) }}</h2>
            <p class="bmi-label">BMI指数</p>
            <el-progress :percentage="bmiPercentage" :color="bmiColor" :show-text="false" />
            <el-tag :type="bmiStatus.type" class="bmi-tag">{{ bmiStatus.text }}</el-tag>
            <p class="bmi-desc">BMI是身体质量指数，用于评估体重与身高的比例</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '../../store/auth'
import { ElMessage } from 'element-plus'
import { User, Edit, TrendCharts } from '@element-plus/icons-vue'
import { updateMember } from '../../api/member'

const authStore = useAuthStore()
const editMode = ref(false)

const memberInfo = ref({
  memberAccount: '',
  memberName: '',
  memberGender: '',
  memberAge: 0,
  memberPhone: '',
  memberHeight: 0,
  memberWeight: 0,
  cardBeginDate: '',
  cardExpireDate: '',
  cardClass: ''
})

const editForm = ref({})

const bmi = computed(() => {
  if (memberInfo.value.memberHeight && memberInfo.value.memberWeight) {
    const heightInMeters = memberInfo.value.memberHeight / 100
    return memberInfo.value.memberWeight / (heightInMeters * heightInMeters)
  }
  return null
})

const bmiPercentage = computed(() => {
  if (!bmi.value) return 0
  return Math.min((bmi.value / 30) * 100, 100)
})

const bmiColor = computed(() => {
  if (!bmi.value) return '#909399'
  if (bmi.value < 18.5) return '#3B82F6'
  if (bmi.value < 25) return '#10B981'
  if (bmi.value < 30) return '#F59E0B'
  return '#EF4444'
})

const bmiStatus = computed(() => {
  if (!bmi.value) return { type: 'info', text: '未知' }
  if (bmi.value < 18.5) return { type: 'info', text: '偏瘦' }
  if (bmi.value < 25) return { type: 'success', text: '正常' }
  if (bmi.value < 30) return { type: 'warning', text: '超重' }
  return { type: 'danger', text: '肥胖' }
})

const daysUntilExpiry = computed(() => {
  if (!memberInfo.value.cardExpireDate) return null
  const now = new Date()
  const expiry = new Date(memberInfo.value.cardExpireDate)
  const days = Math.floor((expiry - now) / (1000 * 60 * 60 * 24))
  return days
})

const formatDate = (dateString) => {
  if (!dateString) return '未设置'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

const loadMemberInfo = () => {
  // 从authStore获取用户信息
  if (authStore.userInfo) {
    memberInfo.value = { ...authStore.userInfo }
    editForm.value = { ...authStore.userInfo }
  }
}

const saveProfile = async () => {
  try {
    // 调用API保存到后端
    const res = await updateMember(editForm.value.memberAccount, editForm.value)
    
    if (res.success) {
      // 更新本地数据
      memberInfo.value = { ...editForm.value }
      
      // 更新 authStore 和 localStorage
      authStore.userInfo = { ...editForm.value }
      localStorage.setItem('userInfo', JSON.stringify(editForm.value))
      
      editMode.value = false
      ElMessage.success('保存成功')
      
      console.log('Profile saved successfully:', {
        memberInfo: memberInfo.value,
        authStoreInfo: authStore.userInfo,
        localStorageInfo: JSON.parse(localStorage.getItem('userInfo'))
      })
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存个人信息失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

onMounted(() => {
  loadMemberInfo()
})
</script>

<style scoped>
.user-profile {
  max-width: 1400px;
  margin: 0 auto;
}

.profile-container {
  display: grid;
  grid-template-columns: 350px 1fr;
  gap: 2rem;
}

/* ========== 个人卡片 ========== */
.profile-card {
  padding: 2rem;
  text-align: center;
  position: sticky;
  top: 80px;
  height: fit-content;
}

.avatar-section {
  margin-bottom: 2rem;
}

.user-avatar {
  margin-bottom: 1rem;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
}

.user-name {
  margin: 0.5rem 0;
  font-size: 1.5rem;
  font-weight: 600;
}

.join-date {
  color: var(--text-secondary);
  font-size: 0.875rem;
  margin: 0.5rem 0 0 0;
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin: 2rem 0;
  padding: 1.5rem 0;
  border-top: 1px solid var(--border-color);
  border-bottom: 1px solid var(--border-color);
}

.stat-item {
  text-align: center;
}

.stat-item h3 {
  margin: 0 0 0.25rem 0;
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--primary-color);
}

.stat-item p {
  margin: 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.edit-btn {
  width: 100%;
}

/* ========== 信息区域 ========== */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.info-card {
  padding: 1.5rem;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 1.5rem 0;
  font-size: 1.25rem;
  font-weight: 600;
  padding-bottom: 1rem;
  border-bottom: 2px solid var(--primary-color);
}

.info-form {
  margin-top: 1rem;
}

.info-value {
  font-weight: 500;
  color: var(--text-primary);
}

/* ========== BMI区域 ========== */
.bmi-section {
  text-align: center;
  padding: 2rem;
}

.bmi-value {
  font-size: 3rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  color: var(--primary-color);
}

.bmi-label {
  margin: 0 0 1.5rem 0;
  color: var(--text-secondary);
  font-size: 1.125rem;
}

.bmi-tag {
  margin: 1rem 0;
}

.bmi-desc {
  margin: 1rem 0 0 0;
  color: var(--text-tertiary);
  font-size: 0.875rem;
}

/* ========== 响应式 ========== */
@media (max-width: 1024px) {
  .profile-container {
    grid-template-columns: 1fr;
  }

  .profile-card {
    position: static;
  }
}
</style>
