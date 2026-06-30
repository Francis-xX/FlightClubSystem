<template>
  <div class="coach-certification-page">
    <div class="page-header">
      <div>
        <h1 class="page-title">教练资质认证管理</h1>
        <p class="page-subtitle">证书台账、待审核提醒、过期预警统一管理</p>
      </div>
      <div class="header-actions">
        <el-button @click="loadData" :loading="loading">刷新数据</el-button>
        <el-button type="primary" @click="openCreateDialog">新增证书</el-button>
      </div>
    </div>

    <el-alert v-if="loadError" type="error" :closable="false" show-icon :title="loadError" class="status-alert" />

    <div class="overview-grid">
      <div class="metric-card accent-blue">
        <div class="metric-label">证书总数</div>
        <div class="metric-value">{{ overview.totalCount || 0 }}</div>
        <div class="metric-tip">完整记录所有教练认证资产</div>
      </div>
      <div class="metric-card accent-amber">
        <div class="metric-label">待审核</div>
        <div class="metric-value">{{ overview.pendingCount || 0 }}</div>
        <div class="metric-tip">需要尽快处理，避免合规滞后</div>
      </div>
      <div class="metric-card accent-red">
        <div class="metric-label">30 天内到期</div>
        <div class="metric-value">{{ overview.expiringSoonCount || 0 }}</div>
        <div class="metric-tip">高亮预警，便于提前续证</div>
      </div>
      <div class="metric-card accent-green">
        <div class="metric-label">已通过</div>
        <div class="metric-value">{{ overview.approvedCount || 0 }}</div>
        <div class="metric-tip">已审核通过，可对外展示资质</div>
      </div>
    </div>

    <el-card class="alert-card" shadow="never" v-if="pendingCount > 0 || urgentExpiryCount > 0">
      <div class="alert-strip">
        <div class="alert-item pending" v-if="pendingCount > 0">
          <span class="alert-badge">待办</span>
          当前有 <strong>{{ pendingCount }}</strong> 份证书待审核
        </div>
        <div class="alert-item danger" v-if="urgentExpiryCount > 0">
          <span class="alert-badge">预警</span>
          当前有 <strong>{{ urgentExpiryCount }}</strong> 份证书已过期或 7 天内到期
        </div>
      </div>
    </el-card>

    <el-card class="filter-card" shadow="never">
      <el-row :gutter="16">
        <el-col :span="6"><el-input v-model="keyword" placeholder="搜索教练 / 证书名称 / 编号" clearable /></el-col>
        <el-col :span="5">
          <el-select v-model="statusFilter" placeholder="审核状态" clearable style="width: 100%">
            <el-option label="待审核" value="待审核" />
            <el-option label="已通过" value="已通过" />
            <el-option label="已拒绝" value="已拒绝" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-select v-model="expiryFilter" placeholder="到期状态" clearable style="width: 100%">
            <el-option label="已过期" value="expired" />
            <el-option label="7天内到期" value="urgent" />
            <el-option label="30天内到期" value="soon" />
            <el-option label="有效" value="valid" />
          </el-select>
        </el-col>
        <el-col :span="8" class="filter-actions"><el-button @click="resetFilters">重置筛选</el-button></el-col>
      </el-row>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>证书列表</span>
          <div class="header-mini-actions">
            <el-tag type="warning" v-if="pendingCount > 0">{{ pendingCount }} 条待审核</el-tag>
            <el-tag v-if="filteredList.length === 0 && !loading" type="info">暂无数据</el-tag>
          </div>
        </div>
      </template>

      <template v-if="loading">
        <div class="coach-cert-skeleton-list">
          <div v-for="item in 6" :key="`coach-cert-skeleton-${item}`" class="coach-cert-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="coach-cert-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 52px" />
                  <el-skeleton-item variant="text" style="width: 170px" />
                  <el-skeleton-item variant="text" style="width: 150px" />
                  <el-skeleton-item variant="text" style="width: 92px" />
                  <el-skeleton-item variant="text" style="width: 72px" />
                  <el-skeleton-item variant="text" style="width: 150px" />
                  <el-skeleton-item variant="text" style="width: 150px" />
                  <el-skeleton-item variant="text" style="width: 92px" />
                  <el-skeleton-item variant="text" style="width: 150px" />
                  <el-skeleton-item variant="button" style="width: 180px; height: 32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <el-table v-else :data="filteredList" style="width: 100%" :row-class-name="tableRowClassName">
        <el-table-column prop="certificationId" label="ID" width="72" />
        <el-table-column label="教练信息" min-width="180">
          <template #default="scope">
            <div class="coach-cell">
              <div class="coach-avatar">{{ getAvatarText(scope.row.employeeName) }}</div>
              <div>
                <div class="coach-name">{{ scope.row.employeeName || '未知教练' }}</div>
                <div class="coach-meta">工号 {{ scope.row.employeeAccount }} · {{ scope.row.staff || '未设置岗位' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="certificationName" label="证书名称" min-width="180" />
        <el-table-column prop="certificationType" label="类型" width="130" />
        <el-table-column prop="coachLevel" label="等级" width="100" />
        <el-table-column prop="certificationNumber" label="证书编号" min-width="160" show-overflow-tooltip />
        <el-table-column label="有效期" width="170">
          <template #default="scope">
            <div class="expiry-block">
              <div>{{ scope.row.expiryDate || '-' }}</div>
              <div class="expiry-text" :class="expiryClass(scope.row)">{{ formatExpiryText(scope.row) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" width="120">
          <template #default="scope"><el-tag :type="reviewTagType(scope.row.reviewStatus)">{{ scope.row.reviewStatus || '待审核' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="reviewRemarks" label="审核备注" min-width="180" show-overflow-tooltip>
          <template #default="scope"><span>{{ scope.row.reviewRemarks || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="260">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.reviewStatus === '待审核'" size="small" type="success" @click="openReviewDialog(scope.row, '已通过')">通过</el-button>
            <el-button v-if="scope.row.reviewStatus === '待审核'" size="small" type="danger" plain @click="openReviewDialog(scope.row, '已拒绝')">驳回</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="当前暂无教练资质数据" /></template>
      </el-table>
    </el-card>

    <el-dialog v-model="editDialogVisible" :title="form.certificationId ? '编辑教练证书' : '新增教练证书'" width="720px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" class="form-grid">
        <el-form-item label="教练" prop="employeeAccount">
          <el-select v-model="form.employeeAccount" placeholder="请选择教练" filterable style="width: 100%">
            <el-option v-for="coach in coachOptions" :key="coach.employeeAccount" :label="coach.employeeName + '（' + coach.employeeAccount + '）'" :value="coach.employeeAccount" />
          </el-select>
        </el-form-item>
        <el-form-item label="证书名称" prop="certificationName"><el-input v-model="form.certificationName" placeholder="例如：国家职业资格健身教练证" /></el-form-item>
        <el-form-item label="证书类型" prop="certificationType"><el-input v-model="form.certificationType" placeholder="例如：搏击教练证 / 私教认证" /></el-form-item>
        <el-form-item label="证书编号" prop="certificationNumber"><el-input v-model="form.certificationNumber" placeholder="请输入唯一证书编号" /></el-form-item>
        <el-form-item label="颁发日期" prop="issueDate"><el-date-picker v-model="form.issueDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="到期日期" prop="expiryDate"><el-date-picker v-model="form.expiryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="颁发机构" prop="issuingOrganization"><el-input v-model="form.issuingOrganization" placeholder="请输入颁发机构" /></el-form-item>
        <el-form-item label="教练等级" prop="coachLevel">
          <el-select v-model="form.coachLevel" placeholder="请选择等级" style="width: 100%">
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
          </el-select>
        </el-form-item>
        <el-form-item label="证书附件"><el-input v-model="form.certificateUrl" placeholder="可填写文件路径或链接" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewDialogVisible" :title="reviewAction === '已通过' ? '审核通过' : '驳回证书'" width="500px">
      <div class="review-summary" v-if="currentRow">
        <div><strong>{{ currentRow.certificationName }}</strong></div>
        <div>{{ currentRow.employeeName }} · {{ currentRow.certificationNumber }}</div>
      </div>
      <el-form label-width="90px">
        <el-form-item label="审核结果"><el-tag :type="reviewAction === '已通过' ? 'success' : 'danger'">{{ reviewAction }}</el-tag></el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="reviewForm.reviewRemarks" type="textarea" :rows="4" :placeholder="reviewAction === '已通过' ? '可填写通过说明或补充备注' : '请填写驳回原因，便于教练后续整改'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewSubmitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addCoachCertification, deleteCoachCertification, getCoachCertificationList, getCoachCertificationOverview, reviewCoachCertification, updateCoachCertification } from '../../api/coachCertification'
import { getEmployeeList } from '../../api/employee'

const loading = ref(false)
const submitting = ref(false)
const reviewSubmitting = ref(false)
const certificationList = ref([])
const coachOptions = ref([])
const overview = ref({})
const loadError = ref('')
const keyword = ref('')
const statusFilter = ref('')
const expiryFilter = ref('')
const editDialogVisible = ref(false)
const reviewDialogVisible = ref(false)
const formRef = ref(null)
const currentRow = ref(null)
const reviewAction = ref('已通过')
const reviewForm = ref({ reviewRemarks: '' })

const defaultForm = () => ({ certificationId: null, employeeAccount: null, certificationName: '', certificationType: '', certificationNumber: '', issueDate: '', expiryDate: '', issuingOrganization: '', certificateUrl: '', coachLevel: '初级' })
const form = ref(defaultForm())
const rules = {
  employeeAccount: [{ required: true, message: '请选择教练', trigger: 'change' }],
  certificationName: [{ required: true, message: '请输入证书名称', trigger: 'blur' }],
  certificationType: [{ required: true, message: '请输入证书类型', trigger: 'blur' }],
  certificationNumber: [{ required: true, message: '请输入证书编号', trigger: 'blur' }],
  issueDate: [{ required: true, message: '请选择颁发日期', trigger: 'change' }],
  expiryDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }],
  issuingOrganization: [{ required: true, message: '请输入颁发机构', trigger: 'blur' }],
  coachLevel: [{ required: true, message: '请选择教练等级', trigger: 'change' }]
}

const pendingCount = computed(() => Number(overview.value.pendingCount || 0))
const urgentExpiryCount = computed(() => certificationList.value.filter(item => item.daysRemaining !== null && item.daysRemaining !== undefined && item.daysRemaining <= 7).length)
const filteredList = computed(() => certificationList.value.filter(item => {
  const key = keyword.value.trim().toLowerCase()
  const keywordMatch = !key || [item.employeeName, item.certificationName, item.certificationNumber, item.certificationType].some(text => String(text || '').toLowerCase().includes(key))
  const statusMatch = !statusFilter.value || item.reviewStatus === statusFilter.value
  const days = item.daysRemaining
  let expiryMatch = true
  if (expiryFilter.value === 'expired') expiryMatch = days !== null && days !== undefined && days < 0
  else if (expiryFilter.value === 'urgent') expiryMatch = days !== null && days !== undefined && days >= 0 && days <= 7
  else if (expiryFilter.value === 'soon') expiryMatch = days !== null && days !== undefined && days >= 0 && days <= 30
  else if (expiryFilter.value === 'valid') expiryMatch = days !== null && days !== undefined && days > 30
  return keywordMatch && statusMatch && expiryMatch
}))

const loadData = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const results = await Promise.allSettled([
      getCoachCertificationList(),
      getCoachCertificationOverview(),
      getEmployeeList()
    ])
    const listRes = results[0]
    const overviewRes = results[1]
    const employeeRes = results[2]

    certificationList.value = listRes.status === 'fulfilled' && listRes.value.success ? (listRes.value.data || []) : []
    overview.value = overviewRes.status === 'fulfilled' && overviewRes.value.success
      ? (overviewRes.value.data || {})
      : { totalCount: certificationList.value.length, pendingCount: 0, approvedCount: 0, expiringSoonCount: 0, rejectedCount: 0, expiredCount: 0 }
    coachOptions.value = employeeRes.status === 'fulfilled' && employeeRes.value.success
      ? (employeeRes.value.data || []).filter(item => item.staff && item.staff.includes('教练'))
      : []

    if (results.some(item => item.status === 'rejected')) {
      loadError.value = '部分数据加载失败，请确认后端服务和数据库脚本是否已执行。'
    }
  } catch (error) {
    certificationList.value = []
    coachOptions.value = []
    overview.value = { totalCount: 0, pendingCount: 0, approvedCount: 0, expiringSoonCount: 0, rejectedCount: 0, expiredCount: 0 }
    loadError.value = '页面数据加载失败，请检查接口和后端日志。'
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  keyword.value = ''
  statusFilter.value = ''
  expiryFilter.value = ''
}

const getAvatarText = (name) => String(name || '教').slice(0, 1)
const reviewTagType = (status) => status === '已通过' ? 'success' : (status === '已拒绝' ? 'danger' : 'warning')
const expiryClass = (row) => {
  const days = row.daysRemaining
  if (days === null || days === undefined) return 'neutral'
  if (days < 0) return 'expired'
  if (days <= 7) return 'urgent'
  if (days <= 30) return 'soon'
  return 'valid'
}
const formatExpiryText = (row) => {
  const days = row.daysRemaining
  if (days === null || days === undefined) return '未设置有效期'
  if (days < 0) return '已过期 ' + Math.abs(days) + ' 天'
  if (days === 0) return '今天到期'
  if (days <= 7) return days + ' 天内到期'
  if (days <= 30) return days + ' 天后到期'
  return '证书有效'
}
const tableRowClassName = ({ row }) => {
  const days = row.daysRemaining
  if (days !== null && days !== undefined && days < 0) return 'row-expired'
  if (days !== null && days !== undefined && days <= 7) return 'row-urgent'
  return ''
}

const openCreateDialog = () => {
  form.value = defaultForm()
  editDialogVisible.value = true
}
const openEditDialog = (row) => {
  form.value = row ? {
    certificationId: row.certificationId,
    employeeAccount: row.employeeAccount,
    certificationName: row.certificationName,
    certificationType: row.certificationType,
    certificationNumber: row.certificationNumber,
    issueDate: row.issueDate,
    expiryDate: row.expiryDate,
    issuingOrganization: row.issuingOrganization,
    certificateUrl: row.certificateUrl,
    coachLevel: row.coachLevel || '初级'
  } : defaultForm()
  editDialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { ...form.value }
    const res = payload.certificationId ? await updateCoachCertification(payload.certificationId, payload) : await addCoachCertification(payload)
    if (res.success) {
      ElMessage.success(res.message || '保存成功')
      editDialogVisible.value = false
      await loadData()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存证书信息失败')
  } finally {
    submitting.value = false
  }
}

const openReviewDialog = (row, action) => {
  currentRow.value = row
  reviewAction.value = action
  reviewForm.value = { reviewRemarks: action === '已通过' ? '证书资料已核验，通过认证。' : '' }
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  if (!currentRow.value) return
  reviewSubmitting.value = true
  try {
    const res = await reviewCoachCertification(currentRow.value.certificationId, {
      reviewStatus: reviewAction.value,
      reviewRemarks: reviewForm.value.reviewRemarks || ''
    })
    if (res.success) {
      ElMessage.success(res.message || '审核成功')
      reviewDialogVisible.value = false
      await loadData()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    ElMessage.error('审核操作失败')
  } finally {
    reviewSubmitting.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除证书“' + row.certificationName + '”吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res = await deleteCoachCertification(row.certificationId)
    if (res.success) {
      ElMessage.success('删除成功')
      await loadData()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.coach-certification-page { display: flex; flex-direction: column; gap: 18px; }
.page-header { display: flex; justify-content: space-between; align-items: center; gap: 16px; padding: 24px 28px; border-radius: 24px; background: radial-gradient(circle at top left, rgba(255, 215, 64, 0.2), transparent 32%), linear-gradient(135deg, #101826 0%, #1a2334 55%, #30180f 100%); color: #f8fbff; box-shadow: 0 14px 30px rgba(16, 24, 38, 0.18); }
.page-title { margin: 0; font-size: 28px; font-weight: 700; letter-spacing: 0.04em; }
.page-subtitle { margin: 8px 0 0; color: rgba(248, 251, 255, 0.72); }
.header-actions { display: flex; gap: 12px; }
.overview-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.metric-card { position: relative; overflow: hidden; padding: 18px 20px; border-radius: 20px; background: linear-gradient(180deg, #ffffff 0%, #f7f9fc 100%); border: 1px solid rgba(15, 23, 42, 0.06); box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06); }
.metric-card::after { content: ''; position: absolute; top: -18px; right: -18px; width: 90px; height: 90px; border-radius: 50%; opacity: 0.12; }
.accent-blue::after { background: #2563eb; }
.accent-amber::after { background: #f59e0b; }
.accent-red::after { background: #dc2626; }
.accent-green::after { background: #059669; }
.metric-label { font-size: 13px; color: #64748b; }
.metric-value { margin-top: 10px; font-size: 34px; line-height: 1; font-weight: 800; color: #0f172a; }
.metric-tip { margin-top: 10px; color: #94a3b8; font-size: 12px; }
.status-alert { border-radius: 16px; }
.alert-card, .filter-card, .table-card { border-radius: 20px; }
.alert-strip { display: flex; gap: 12px; flex-wrap: wrap; }
.alert-item { display: inline-flex; align-items: center; gap: 8px; padding: 10px 14px; border-radius: 999px; font-size: 14px; }
.alert-item.pending { background: rgba(245, 158, 11, 0.12); color: #b45309; }
.alert-item.danger { background: rgba(220, 38, 38, 0.12); color: #b91c1c; }
.alert-badge { display: inline-flex; align-items: center; justify-content: center; min-width: 42px; height: 24px; padding: 0 10px; border-radius: 999px; font-size: 12px; color: #fff; background: currentColor; filter: saturate(0.9); }
.filter-actions, .header-mini-actions { display: flex; justify-content: flex-end; gap: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.coach-cell { display: flex; align-items: center; gap: 12px; }
.coach-avatar { width: 38px; height: 38px; border-radius: 12px; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #1d4ed8, #0f766e); color: #fff; font-weight: 700; }
.coach-name { font-weight: 700; color: #0f172a; }
.coach-meta { margin-top: 4px; font-size: 12px; color: #64748b; }
.expiry-block { display: flex; flex-direction: column; gap: 4px; }
.expiry-text { font-size: 12px; font-weight: 700; }
.expiry-text.valid { color: #059669; }
.expiry-text.soon { color: #d97706; }
.expiry-text.urgent, .expiry-text.expired { color: #dc2626; }
.expiry-text.neutral { color: #64748b; }
.review-summary { margin-bottom: 16px; padding: 14px 16px; border-radius: 16px; background: #f8fafc; color: #334155; }
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 16px; }
.form-grid :deep(.el-form-item:last-child) { grid-column: 1 / -1; }
:deep(.row-expired) { --el-table-tr-bg-color: rgba(254, 226, 226, 0.7); }
:deep(.row-urgent) { --el-table-tr-bg-color: rgba(254, 243, 199, 0.72); }
@media (max-width: 1200px) { .overview-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 900px) {
  .page-header, .card-header { flex-direction: column; align-items: flex-start; }
  .header-actions, .filter-actions, .header-mini-actions { width: 100%; justify-content: flex-start; }
  .form-grid { grid-template-columns: 1fr; }
}
@media (max-width: 768px) { .overview-grid { grid-template-columns: 1fr; } }
</style>
