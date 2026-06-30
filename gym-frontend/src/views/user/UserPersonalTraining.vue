<template>
  <div class="personal-training-page">
    <div class="page-header">
      <div>
        <h1>私教预约</h1>
        <p>自主选择教练与训练时段，快速安排一对一课程</p>
      </div>
      <el-button type="primary" @click="openCreateDialog"><el-icon><Plus /></el-icon>新建预约</el-button>
    </div>

    <div class="hero-panel">
      <div class="hero-copy">
        <span class="eyebrow">PERSONAL TRAINING</span>
        <h2>把你的训练时间，交给真正适合你的教练</h2>
        <p>支持自定义日期、开始时间、结束时间，并实时选择可预约教练。</p>
      </div>
      <div class="hero-stats">
        <div class="stat-card glass-card"><span class="stat-label">总预约</span><strong>{{ appointments.length }}</strong></div>
        <div class="stat-card glass-card pending"><span class="stat-label">待开始</span><strong>{{ pendingCount }}</strong></div>
        <div class="stat-card glass-card success"><span class="stat-label">已完成</span><strong>{{ completedCount }}</strong></div>
      </div>
    </div>

    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :xs="24" :md="10"><el-input v-model="searchKey" placeholder="搜索教练姓名 / 备注" clearable><template #prefix><el-icon><Search /></el-icon></template></el-input></el-col>
        <el-col :xs="24" :md="6"><el-select v-model="statusFilter" placeholder="状态筛选" style="width: 100%"><el-option label="全部状态" value="all" /><el-option label="待开始" value="pending" /><el-option label="已完成" value="completed" /><el-option label="已取消" value="cancelled" /></el-select></el-col>
        <el-col :xs="24" :md="8" class="filter-action"><el-button @click="loadData" :loading="loading">刷新列表</el-button></el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <template v-if="loading">
        <div class="appointment-skeleton-list">
          <div v-for="item in 5" :key="`appointment-skeleton-${item}`" class="appointment-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="appointment-skeleton-content">
                  <el-skeleton-item variant="text" style="width:16%" />
                  <el-skeleton-item variant="text" style="width:14%" />
                  <el-skeleton-item variant="text" style="width:18%" />
                  <el-skeleton-item variant="text" style="width:16%" />
                  <el-skeleton-item variant="text" style="width:10%" />
                  <el-skeleton-item variant="text" style="width:18%" />
                  <el-skeleton-item variant="button" style="width:180px;height:32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table :data="filteredAppointments" style="width: 100%">
          <el-table-column prop="coachName" label="教练" min-width="140" />
          <el-table-column label="预约日期" min-width="120"><template #default="{ row }">{{ row.appointmentDate || '--' }}</template></el-table-column>
          <el-table-column label="预约时段" min-width="170"><template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template></el-table-column>
          <el-table-column prop="coachPhone" label="教练电话" min-width="140" />
          <el-table-column label="状态" width="110"><template #default="{ row }"><el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag></template></el-table-column>
          <el-table-column prop="remarks" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column label="操作" min-width="260" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status !== 'cancelled'" size="small" type="primary" plain @click="openEditDialog(row)">编辑</el-button>
              <el-button v-if="row.status === 'pending' || !row.status" size="small" type="success" plain @click="changeStatus(row, 'completed')">完成</el-button>
              <el-button v-if="row.status === 'pending' || !row.status" size="small" type="warning" plain @click="changeStatus(row, 'cancelled')">取消</el-button>
              <el-button size="small" type="danger" plain @click="removeAppointment(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="filteredAppointments.length === 0" description="暂无私教预约记录" />
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.appointmentId ? '编辑私教预约' : '新建私教预约'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="选择教练" prop="coachAccount"><el-select v-model="form.coachAccount" placeholder="请选择教练" style="width: 100%"><el-option v-for="coach in coaches" :key="coach.employeeAccount" :label="`${coach.employeeName} · ${coach.staff || '教练'}`" :value="coach.employeeAccount" /></el-select></el-form-item>
        <el-form-item label="预约日期" prop="appointmentDate"><el-date-picker v-model="form.appointmentDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" /></el-form-item>
        <el-form-item label="开始时间" prop="startTime"><el-time-select v-model="form.startTime" start="06:00" step="00:30" end="22:30" placeholder="开始时间" style="width: 100%" /></el-form-item>
        <el-form-item label="结束时间" prop="endTime"><el-time-select v-model="form.endTime" start="06:30" step="00:30" end="23:00" placeholder="结束时间" style="width: 100%" /></el-form-item>
        <el-form-item label="预约备注"><el-input v-model="form.remarks" type="textarea" :rows="3" maxlength="120" show-word-limit placeholder="可填写训练目标、部位偏好等" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitForm">保存预约</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getCoachList, getMemberPersonalTrainingAppointments, createPersonalTrainingAppointment, updatePersonalTrainingAppointment, updatePersonalTrainingAppointmentStatus, deletePersonalTrainingAppointment } from '@/api/personalTraining'
import { useAuthStore } from '@/store/auth'
const authStore = useAuthStore()
const loading = ref(false), submitting = ref(false), dialogVisible = ref(false), coaches = ref([]), appointments = ref([]), searchKey = ref(''), statusFilter = ref('all'), formRef = ref(null)
const createDefaultForm = () => ({ appointmentId: null, coachAccount: null, appointmentDate: '', startTime: '', endTime: '', remarks: '', status: 'pending' })
const form = reactive(createDefaultForm())
const rules = { coachAccount: [{ required: true, message: '请选择教练', trigger: 'change' }], appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }], startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }], endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }] }
const memberAccount = computed(() => authStore.userInfo?.memberAccount || JSON.parse(localStorage.getItem('userInfo') || '{}').memberAccount)
const pendingCount = computed(() => appointments.value.filter(item => item.status === 'pending' || !item.status).length)
const completedCount = computed(() => appointments.value.filter(item => item.status === 'completed').length)
const filteredAppointments = computed(() => { const keyword = searchKey.value.trim().toLowerCase(); return appointments.value.filter(item => (!keyword || item.coachName?.toLowerCase().includes(keyword) || item.remarks?.toLowerCase().includes(keyword)) && (statusFilter.value === 'all' || (item.status || 'pending') === statusFilter.value)) })
const statusText = (status) => status === 'completed' ? '已完成' : status === 'cancelled' ? '已取消' : '待开始'
const statusTagType = (status) => status === 'completed' ? 'success' : status === 'cancelled' ? 'info' : 'warning'
const resetForm = () => { Object.assign(form, createDefaultForm()); formRef.value?.clearValidate() }
const loadData = async () => { if (!memberAccount.value) return; loading.value = true; try { const [coachRes, appointmentRes] = await Promise.all([getCoachList(), getMemberPersonalTrainingAppointments(memberAccount.value)]); coaches.value = coachRes.success ? (coachRes.data || []) : []; appointments.value = appointmentRes.success ? (appointmentRes.data || []) : [] } catch { ElMessage.error('加载私教预约信息失败') } finally { loading.value = false } }
const openCreateDialog = () => { resetForm(); dialogVisible.value = true }
const openEditDialog = (row) => { resetForm(); Object.assign(form, { appointmentId: row.appointmentId, coachAccount: row.coachAccount, appointmentDate: row.appointmentDate, startTime: row.startTime, endTime: row.endTime, remarks: row.remarks, status: row.status || 'pending' }); dialogVisible.value = true }
const submitForm = async () => { if (!formRef.value) return; try { await formRef.value.validate(); if (form.endTime <= form.startTime) return ElMessage.warning('结束时间必须晚于开始时间'); submitting.value = true; const payload = { memberAccount: memberAccount.value, coachAccount: form.coachAccount, appointmentDate: form.appointmentDate, startTime: form.startTime, endTime: form.endTime, remarks: form.remarks, status: form.status || 'pending' }; const res = form.appointmentId ? await updatePersonalTrainingAppointment(form.appointmentId, payload) : await createPersonalTrainingAppointment(payload); if (res.success) { ElMessage.success(form.appointmentId ? '预约修改成功' : '预约创建成功'); dialogVisible.value = false; loadData() } else ElMessage.error(res.message || '保存失败') } catch (error) { if (error?.message) ElMessage.error(error.message) } finally { submitting.value = false } }
const changeStatus = async (row, status) => { try { await ElMessageBox.confirm(`确定要${status === 'completed' ? '标记为完成' : '取消该预约'}吗？`, '提示', { type: 'warning' }); const res = await updatePersonalTrainingAppointmentStatus(row.appointmentId, status); if (res.success) { ElMessage.success('状态更新成功'); loadData() } else ElMessage.error(res.message || '状态更新失败') } catch (error) { if (error !== 'cancel') ElMessage.error('状态更新失败') } }
const removeAppointment = async (row) => { try { await ElMessageBox.confirm('删除后不可恢复，确定继续吗？', '删除预约', { type: 'warning' }); const res = await deletePersonalTrainingAppointment(row.appointmentId); if (res.success) { ElMessage.success('删除成功'); loadData() } else ElMessage.error(res.message || '删除失败') } catch (error) { if (error !== 'cancel') ElMessage.error('删除失败') } }
onMounted(() => { loadData() })
</script>

<style scoped>
.personal-training-page{max-width:1400px;margin:0 auto}.page-header{display:flex;justify-content:space-between;align-items:center;gap:16px;margin-bottom:20px}.page-header h1{margin:0;font-size:32px;color:var(--text-primary)}.page-header p{margin:8px 0 0;color:var(--text-secondary)}.hero-panel{display:grid;grid-template-columns:1.4fr 1fr;gap:18px;padding:28px;border-radius:24px;margin-bottom:20px;background:radial-gradient(circle at top left,rgba(255,140,66,.34),transparent 34%),radial-gradient(circle at bottom right,rgba(0,194,168,.22),transparent 28%),linear-gradient(135deg,#171717 0%,#232946 48%,#0f766e 100%);color:#fff;box-shadow:0 18px 40px rgba(15,23,42,.22)}.eyebrow{display:inline-block;margin-bottom:10px;letter-spacing:.24em;font-size:12px;color:rgba(255,255,255,.72)}.hero-copy h2{margin:0 0 10px;font-size:30px;line-height:1.25}.hero-copy p{margin:0;max-width:520px;color:rgba(255,255,255,.8)}.hero-stats{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;align-self:end}.glass-card{padding:18px;border-radius:20px;backdrop-filter:blur(12px);background:rgba(255,255,255,.12);border:1px solid rgba(255,255,255,.18)}.stat-label{display:block;font-size:13px;margin-bottom:10px;color:rgba(255,255,255,.74)}.glass-card strong{font-size:30px}.filter-card,.table-card{border-radius:18px;margin-bottom:20px}.filter-action{display:flex;justify-content:flex-end}:deep(.el-card__body){border-radius:18px}.appointment-skeleton-list{display:flex;flex-direction:column;gap:12px}.appointment-skeleton-row{padding:14px 0;border-bottom:1px solid var(--el-border-color-light)}.appointment-skeleton-row:last-child{border-bottom:none;padding-bottom:0}.appointment-skeleton-content{display:grid;grid-template-columns:1fr .9fr 1.1fr 1fr .8fr 1.1fr 180px;gap:12px;align-items:center}@media (max-width:960px){.hero-panel{grid-template-columns:1fr}.hero-stats{grid-template-columns:1fr 1fr 1fr}.appointment-skeleton-content{grid-template-columns:repeat(3,1fr)}}@media (max-width:768px){.page-header{flex-direction:column;align-items:flex-start}.hero-stats{grid-template-columns:1fr}.filter-action{justify-content:flex-start;margin-top:12px}.appointment-skeleton-content{grid-template-columns:repeat(2,1fr)}}
</style>
