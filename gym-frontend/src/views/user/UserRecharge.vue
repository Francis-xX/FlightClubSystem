<template>
  <div class="recharge-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><CreditCard /></el-icon>
        <span>会员充值续费</span>
      </h1>
      <p class="page-subtitle">选择适合您的套餐，轻松续费会员卡</p>
    </div>

    <!-- 充值套餐卡片 -->
    <div class="packages-grid">
      <div 
        v-for="(pkg, type) in packages" 
        :key="type"
        class="package-card"
        :class="{ 'selected': selectedPackage === type }"
        @click="selectPackage(type)"
      >
        <div class="package-header">
          <div class="package-icon">
            <el-icon v-if="type === '月卡'"><Clock /></el-icon>
            <el-icon v-else-if="type === '季卡'"><Calendar /></el-icon>
            <el-icon v-else><Trophy /></el-icon>
          </div>
          <h3 class="package-name">{{ pkg.type }}</h3>
        </div>

        <div class="package-content">
          <p class="package-description">{{ pkg.description }}</p>
          <div class="package-duration">
            <span class="label">有效期：</span>
            <span class="value">{{ pkg.duration }}天</span>
          </div>
        </div>

        <div class="package-footer">
          <div class="price-section">
            <span class="currency">¥</span>
            <span class="price">{{ pkg.price }}</span>
          </div>
          <el-button 
            v-if="selectedPackage === type"
            type="primary" 
            size="small"
            :loading="loading"
            @click.stop="handleRecharge"
          >
            确认充值
          </el-button>
          <el-button 
            v-else
            type="info" 
            size="small"
            plain
          >
            选择
          </el-button>
        </div>

        <div v-if="selectedPackage === type" class="selected-badge">
          <el-icon><SuccessFilled /></el-icon>
        </div>
      </div>
    </div>

    <!-- 充值信息表单 -->
    <div v-if="selectedPackage" class="recharge-form-section custom-card">
      <h2 class="section-title">
        <el-icon><DocumentCopy /></el-icon>
        <span>充值信息</span>
      </h2>

      <el-form :model="rechargeForm" label-width="120px" class="recharge-form">
        <el-form-item label="会员账号">
          <el-input v-model="rechargeForm.memberAccount" disabled />
        </el-form-item>

        <el-form-item label="会员姓名">
          <el-input v-model="memberName" disabled />
        </el-form-item>

        <el-form-item label="充值类型">
          <el-input v-model="selectedPackage" disabled />
        </el-form-item>

        <el-form-item label="充值金额">
          <el-input v-model.number="rechargeForm.amount" disabled>
            <template #suffix>元</template>
          </el-input>
        </el-form-item>

        <el-form-item label="支付方式">
          <el-select v-model="rechargeForm.paymentMethod" placeholder="请选择支付方式">
            <el-option label="现金" value="现金" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="微信" value="微信" />
            <el-option label="银行卡" value="银行卡" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input 
            v-model="rechargeForm.remark" 
            type="textarea" 
            rows="3"
            placeholder="可选：输入充值备注信息"
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            size="large"
            :loading="loading"
            @click="handleRecharge"
          >
            <el-icon><Check /></el-icon>
            <span>确认充值</span>
          </el-button>
          <el-button size="large" @click="resetForm">
            <el-icon><Close /></el-icon>
            <span>取消</span>
          </el-button>
        </el-form-item>
      </el-form>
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

    <!-- 支付二维码对话框 -->
    <el-dialog v-model="qrcodeVisible" title="扫码支付" width="400px" align-center>
      <div class="qrcode-container">
        <div class="qrcode-header">
          <p class="payment-method">{{ paymentMethod }}</p>
          <p class="payment-amount">¥{{ paymentAmount }}</p>
        </div>

        <div class="qrcode-box">
          <svg class="qrcode-svg" viewBox="0 0 200 200">
            <!-- 模拟二维码 -->
            <rect width="200" height="200" fill="white" stroke="#333" stroke-width="2"/>
            <g fill="#333">
              <!-- 左上角定位符 -->
              <rect x="10" y="10" width="40" height="40"/>
              <rect x="15" y="15" width="30" height="30" fill="white"/>
              <rect x="20" y="20" width="20" height="20"/>
              
              <!-- 右上角定位符 -->
              <rect x="150" y="10" width="40" height="40"/>
              <rect x="155" y="15" width="30" height="30" fill="white"/>
              <rect x="160" y="20" width="20" height="20"/>
              
              <!-- 左下角定位符 -->
              <rect x="10" y="150" width="40" height="40"/>
              <rect x="15" y="155" width="30" height="30" fill="white"/>
              <rect x="20" y="160" width="20" height="20"/>
              
              <!-- 随机数据区域 -->
              <rect x="60" y="60" width="8" height="8"/>
              <rect x="75" y="65" width="8" height="8"/>
              <rect x="90" y="70" width="8" height="8"/>
              <rect x="105" y="75" width="8" height="8"/>
              <rect x="120" y="80" width="8" height="8"/>
              <rect x="65" y="95" width="8" height="8"/>
              <rect x="80" y="100" width="8" height="8"/>
              <rect x="95" y="105" width="8" height="8"/>
              <rect x="110" y="110" width="8" height="8"/>
              <rect x="125" y="115" width="8" height="8"/>
              <rect x="70" y="130" width="8" height="8"/>
              <rect x="85" y="135" width="8" height="8"/>
              <rect x="100" y="140" width="8" height="8"/>
              <rect x="115" y="145" width="8" height="8"/>
            </g>
          </svg>
        </div>

        <div class="qrcode-footer">
          <p class="qrcode-tip">请使用{{ paymentMethod }}扫描二维码</p>
          <p class="qrcode-tip-sub">扫描后自动完成支付</p>
          <el-button type="primary" @click="confirmPayment" style="margin-top: 1rem; width: 100%;">
            已完成支付
          </el-button>
          <el-button @click="qrcodeVisible = false" style="width: 100%;">
            取消
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '../../store/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  CreditCard,
  Clock,
  Calendar,
  Trophy,
  DocumentCopy,
  Check,
  Close,
  SuccessFilled,
  List
} from '@element-plus/icons-vue'
import { 
  getRechargePackages, 
  rechargeAndRenew, 
  getMemberRechargeHistory 
} from '../../api/recharge'

const authStore = useAuthStore()

const packages = ref({})
const selectedPackage = ref(null)
const loading = ref(false)
const rechargeHistory = ref([])
const qrcodeVisible = ref(false)
const paymentMethod = ref('')
const paymentAmount = ref(0)

const memberName = computed(() => {
  return authStore.userInfo?.memberName || '用户'
})

const rechargeForm = ref({
  memberAccount: '',
  paymentMethod: '现金',
  amount: 0,
  remark: ''
})

// 初始化
const initData = async () => {
  try {
    // 获取会员账号
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    rechargeForm.value.memberAccount = userInfo.memberAccount

    // 获取充值套餐
    const res = await getRechargePackages()
    if (res.success) {
      packages.value = res.data
    } else {
      ElMessage.error('获取充值套餐失败')
    }

    // 加载充值历史
    loadRechargeHistory()
  } catch (error) {
    console.error('初始化失败:', error)
    ElMessage.error('初始化失败')
  }
}

// 选择套餐
const selectPackage = (type) => {
  selectedPackage.value = type
  const pkg = packages.value[type]
  if (pkg) {
    rechargeForm.value.amount = pkg.price
  }
}

// 处理充值
const handleRecharge = async () => {
  if (!selectedPackage.value) {
    ElMessage.warning('请先选择充值套餐')
    return
  }

  if (!rechargeForm.value.paymentMethod) {
    ElMessage.warning('请选择支付方式')
    return
  }

  // 如果是支付宝或微信，显示二维码
  if (rechargeForm.value.paymentMethod === '支付宝' || rechargeForm.value.paymentMethod === '微信') {
    paymentMethod.value = rechargeForm.value.paymentMethod
    paymentAmount.value = rechargeForm.value.amount
    qrcodeVisible.value = true
    return
  }

  // 现金或银行卡直接处理
  await processRecharge()
}

// 确认支付（二维码扫描后）
const confirmPayment = async () => {
  qrcodeVisible.value = false
  await processRecharge()
}

// 处理充值的核心逻辑
const processRecharge = async () => {
  try {
    await ElMessageBox.confirm(
      `确认充值 ${selectedPackage.value}？金额：¥${rechargeForm.value.amount}`,
      '确认充值',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true

    const res = await rechargeAndRenew({
      memberAccount: rechargeForm.value.memberAccount,
      rechargeType: selectedPackage.value,
      paymentMethod: rechargeForm.value.paymentMethod,
      remark: rechargeForm.value.remark
    })

    if (res.success) {
      ElMessage.success('充值成功！')
      resetForm()
      loadRechargeHistory()
      
      // 更新本地用户信息
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      userInfo.cardClass = selectedPackage.value
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    } else {
      ElMessage.error(res.message || '充值失败')
    }
  } catch (error) {
    if (error.message !== 'cancel') {
      console.error('充值失败:', error)
      ElMessage.error('充值失败')
    }
  } finally {
    loading.value = false
  }
}

// 加载充值历史
const loadRechargeHistory = async () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const memberAccount = userInfo.memberAccount

    if (!memberAccount) {
      ElMessage.warning('请先登录')
      return
    }

    const res = await getMemberRechargeHistory(memberAccount)
    if (res.success) {
      rechargeHistory.value = res.data || []
    } else {
      ElMessage.error('加载充值历史失败')
    }
  } catch (error) {
    console.error('加载充值历史失败:', error)
  }
}

// 重置表单
const resetForm = () => {
  selectedPackage.value = null
  rechargeForm.value.paymentMethod = '现金'
  rechargeForm.value.amount = 0
  rechargeForm.value.remark = ''
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.recharge-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem 1rem;
}

/* ========== 页面头部 ========== */
.page-header {
  text-align: center;
  margin-bottom: 3rem;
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

/* ========== 充值套餐卡片 ========== */
.packages-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.package-card {
  position: relative;
  background: var(--bg-secondary);
  border: 2px solid var(--border-color);
  border-radius: 16px;
  padding: 2rem 1.5rem;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
}

.package-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
  border-color: var(--primary-color);
}

.package-card.selected {
  background: linear-gradient(135deg, var(--primary-color) 0%, rgba(79, 70, 229, 0.1) 100%);
  border-color: var(--primary-color);
  box-shadow: 0 8px 24px rgba(79, 70, 229, 0.2);
}

.selected-badge {
  position: absolute;
  top: -12px;
  right: 20px;
  width: 40px;
  height: 40px;
  background: var(--primary-color);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
}

.package-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.package-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, var(--primary-color), rgba(79, 70, 229, 0.6));
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
}

.package-name {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--text-primary);
}

.package-content {
  flex: 1;
  margin-bottom: 1.5rem;
}

.package-description {
  margin: 0 0 1rem 0;
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.package-duration {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.package-duration .label {
  font-weight: 500;
}

.package-duration .value {
  color: var(--primary-color);
  font-weight: 600;
}

.package-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1.5rem;
  border-top: 1px solid var(--border-color);
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 0.25rem;
}

.currency {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.price {
  font-size: 2rem;
  font-weight: 700;
  color: var(--primary-color);
}

/* ========== 充值表单 ========== */
.recharge-form-section {
  margin-bottom: 3rem;
  padding: 2rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 1.5rem 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--text-primary);
}

.recharge-form {
  max-width: 600px;
}

/* ========== 充值历史 ========== */
.recharge-history-section {
  padding: 2rem;
}

.amount {
  color: var(--primary-color);
  font-weight: 600;
}

/* ========== 二维码对话框 ========== */
.qrcode-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1.5rem;
}

.qrcode-header {
  text-align: center;
  width: 100%;
}

.payment-method {
  margin: 0;
  font-size: 1rem;
  color: var(--text-secondary);
}

.payment-amount {
  margin: 0.5rem 0 0 0;
  font-size: 2rem;
  font-weight: 700;
  color: var(--primary-color);
}

.qrcode-box {
  width: 200px;
  height: 200px;
  background: white;
  border: 2px solid var(--border-color);
  border-radius: 8px;
  padding: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qrcode-svg {
  width: 100%;
  height: 100%;
}

.qrcode-footer {
  text-align: center;
  width: 100%;
}

.qrcode-tip {
  margin: 0;
  font-size: 0.875rem;
  color: var(--text-primary);
  font-weight: 500;
}

.qrcode-tip-sub {
  margin: 0.25rem 0 0 0;
  font-size: 0.75rem;
  color: var(--text-secondary);
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .recharge-container {
    padding: 1rem;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .packages-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .recharge-form {
    max-width: 100%;
  }
}
</style>
