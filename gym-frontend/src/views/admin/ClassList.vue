<template>
  <div class="class-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程列表</span>
          <el-button type="primary" @click="router.push('/admin/classes/add')">
            <el-icon><Plus /></el-icon>
            添加课程
          </el-button>
        </div>
      </template>
      
      <template v-if="loading">
        <div class="class-skeleton-list">
          <div v-for="item in 6" :key="`class-skeleton-${item}`" class="class-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="class-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 10%" />
                  <el-skeleton-item variant="text" style="width: 14%" />
                  <el-skeleton-item variant="text" style="width: 16%" />
                  <el-skeleton-item variant="text" style="width: 16%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="button" style="width: 160px; height: 32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table
          :data="classList"
          style="width: 100%"
        >
          <el-table-column prop="classId" label="课程ID" width="100" />
          <el-table-column prop="className" label="课程名称" width="150" />
          <el-table-column prop="classTeacher" label="教练" width="180">
            <template #default="{ row }">
              <div class="coach-cert-cell">
                <div>{{ row.classTeacher }}</div>
                <el-tag v-if="row.coachCertified" type="success" size="small">{{ row.coachCertificationDisplay }}</el-tag>
                <el-tag v-else type="info" size="small">未认证</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="classTime" label="上课时间" width="180" />
          <el-table-column prop="classCapacity" label="容量" width="100" />
          <el-table-column label="已报名" width="100">
            <template #default="{ row }">
              <el-link 
                type="primary" 
                :underline="false"
                @click="viewEnrolledMembers(row)"
                style="cursor: pointer;"
              >
                {{ row.classEnrolled || 0 }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.classEnrolled >= row.classCapacity ? 'danger' : 'success'">
                {{ row.classEnrolled >= row.classCapacity ? '已满' : '可报名' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="250">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="warning"
                size="small"
                @click="handleChangeId(row)"
              >
                修改ID
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <el-dialog
      v-model="enrollmentDialogVisible"
      :title="`${currentClass?.className} - 报名会员列表`"
      width="600px"
    >
      <template v-if="enrollmentLoading">
        <div class="enrollment-skeleton-list">
          <div v-for="item in 4" :key="`enrollment-skeleton-${item}`" class="enrollment-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="enrollment-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 28%" />
                  <el-skeleton-item variant="text" style="width: 24%" />
                  <el-skeleton-item variant="text" style="width: 30%" />
                  <el-skeleton-item variant="text" style="width: 18%" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table
          :data="enrolledMembers"
          max-height="400"
        >
          <el-table-column prop="memberAccount" label="会员账号" width="120" />
          <el-table-column prop="memberName" label="会员姓名" width="120" />
          <el-table-column prop="orderDate" label="报名时间" width="160">
            <template #default="{ row }">
              {{ formatDate(row.orderDate) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'pending' || !row.status"
                type="success"
                size="small"
                @click="markAsCompleted(row)"
              >
                标记完成
              </el-button>
              <el-button
                v-if="row.status === 'pending' || !row.status"
                type="danger"
                size="small"
                @click="handleCancelEnrollment(row)"
              >
                取消报名
              </el-button>
              <el-tag v-else :type="getStatusTagType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="enrolledMembers.length === 0" style="text-align: center; padding: 20px; color: #999;">
          暂无会员报名
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="changeIdDialog"
      title="修改课程ID"
      width="400px"
    >
      <el-form :model="idForm" label-width="100px">
        <el-form-item label="当前ID">
          <el-input v-model="idForm.oldId" disabled />
        </el-form-item>
        <el-form-item label="新ID">
          <el-input
            v-model="idForm.newId"
            placeholder="请输入新ID"
            type="number"
          />
        </el-form-item>
        <el-alert
          title="注意：修改课程ID会自动更新相关的报名记录"
          type="info"
          :closable="false"
          style="margin-top: 10px;"
        />
      </el-form>
      <template #footer>
        <el-button @click="changeIdDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmChangeId" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getClassList, deleteClass, getClassEnrollments, cancelClassOrder, completeClassOrder } from '../../api/class'
import { updateClassId } from '../../api/admin'

const router = useRouter()
const loading = ref(false)
const classList = ref([])
const enrollmentDialogVisible = ref(false)
const enrollmentLoading = ref(false)
const enrolledMembers = ref([])
const currentClass = ref(null)
const changeIdDialog = ref(false)
const submitting = ref(false)
const idForm = ref({
  oldId: null,
  newId: null
})

const loadClasses = async () => {
  loading.value = true
  try {
    const res = await getClassList()
    if (res.success) {
      classList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载课程列表失败')
  } finally {
    loading.value = false
  }
}

const viewEnrolledMembers = async (classItem) => {
  currentClass.value = classItem
  enrollmentDialogVisible.value = true
  enrollmentLoading.value = true
  
  try {
    const res = await getClassEnrollments(classItem.classId)
    if (res.success) {
      enrolledMembers.value = res.data || []
    } else {
      ElMessage.error(res.message || '获取报名列表失败')
    }
  } catch (error) {
    ElMessage.error('获取报名列表失败')
  } finally {
    enrollmentLoading.value = false
  }
}

const handleCancelEnrollment = async (enrollment) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消 ${enrollment.memberAccount} 的报名吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await cancelClassOrder(enrollment.orderId)
    if (res.success) {
      ElMessage.success('取消成功')
      viewEnrolledMembers(currentClass.value)
      loadClasses()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleEdit = (row) => {
  router.push(`/admin/classes/edit/${row.classId}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除课程 ${row.className} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteClass(row.classId)
    ElMessage.success('删除成功')
    loadClasses()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const markAsCompleted = async (enrollment) => {
  try {
    await ElMessageBox.confirm(
      `确定要标记 ${enrollment.memberAccount} 的课程为已完成吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    const res = await completeClassOrder(enrollment.orderId)
    if (res.success) {
      ElMessage.success('标记成功')
      viewEnrolledMembers(currentClass.value)
    } else {
      ElMessage.error(res.message || '标记失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('标记失败')
    }
  }
}

const getStatusText = (status) => {
  if (status === 'completed') return '已完成'
  if (status === 'pending' || !status) return '待上课'
  if (status === 'cancelled') return '已取消'
  return status
}

const getStatusTagType = (status) => {
  if (status === 'completed') return 'info'
  if (status === 'pending' || !status) return 'success'
  if (status === 'cancelled') return 'warning'
  return 'info'
}

const handleChangeId = (row) => {
  idForm.value = {
    oldId: row.classId,
    newId: null
  }
  changeIdDialog.value = true
}

const confirmChangeId = async () => {
  if (!idForm.value.newId) {
    ElMessage.warning('请输入新ID')
    return
  }
  
  if (idForm.value.newId === idForm.value.oldId) {
    ElMessage.warning('新ID与当前ID相同')
    return
  }
  
  submitting.value = true
  try {
    const res = await updateClassId(
      idForm.value.oldId,
      idForm.value.newId
    )
    
    if (res.success) {
      ElMessage.success('ID修改成功')
      changeIdDialog.value = false
      loadClasses()
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (error) {
    ElMessage.error('修改失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadClasses()
})
</script>

<style scoped>
.class-list {
  width: 100%;
}

.coach-cert-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.class-skeleton-list,
.enrollment-skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.class-skeleton-row,
.enrollment-skeleton-row {
  padding: 14px 0;
  border-bottom: 1px solid var(--el-border-color-light);
}

.class-skeleton-row:last-child,
.enrollment-skeleton-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.class-skeleton-content {
  display: grid;
  grid-template-columns: 1fr 1.2fr 1.4fr 1.4fr .8fr .8fr .8fr 160px;
  gap: 12px;
  align-items: center;
}

.enrollment-skeleton-content {
  display: grid;
  grid-template-columns: 1.2fr 1fr 1.3fr .9fr;
  gap: 12px;
  align-items: center;
}

@media (max-width: 992px) {
  .class-skeleton-content,
  .enrollment-skeleton-content {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .card-header {
    gap: 12px;
    flex-direction: column;
    align-items: flex-start;
  }

  .class-skeleton-content,
  .enrollment-skeleton-content {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
