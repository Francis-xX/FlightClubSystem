<template>
  <div class="employee-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>员工列表</span>
          <el-button type="primary" @click="router.push('/admin/employees/add')">
            <el-icon><Plus /></el-icon>
            添加员工
          </el-button>
        </div>
      </template>
      
      <template v-if="loading">
        <div class="employee-skeleton-list">
          <div v-for="item in 6" :key="`employee-skeleton-${item}`" class="employee-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="employee-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="text" style="width: 10%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 14%" />
                  <el-skeleton-item variant="text" style="width: 10%" />
                  <el-skeleton-item variant="text" style="width: 16%" />
                  <el-skeleton-item variant="text" style="width: 10%" />
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="button" style="width: 160px; height: 32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table
          :data="employeeList"
          style="width: 100%"
        >
          <el-table-column prop="employeeAccount" label="员工账号" width="120" />
          <el-table-column prop="employeeName" label="姓名" width="100" />
          <el-table-column prop="employeeGender" label="性别" width="80" />
          <el-table-column prop="employeeAge" label="年龄" width="80" />
          <el-table-column prop="employeePhone" label="电话" width="130" />
          <el-table-column prop="staff" label="职位" width="120" />
          <el-table-column label="资质认证" width="220">
            <template #default="{ row }">
              <div class="cert-cell">
                <el-tag v-if="row.certified" type="success" size="small">{{ row.certificationDisplay }}</el-tag>
                <el-tag v-else type="info" size="small">未认证</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="salary" label="薪资" width="100">
            <template #default="{ row }">
              <span v-if="row.salary">¥{{ row.salary.toFixed(2) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="entryTime" label="入职时间" width="120" />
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
                @click="handleChangeAccount(row)"
              >
                修改账号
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
      v-model="changeAccountDialog"
      title="修改员工账号"
      width="400px"
    >
      <el-form :model="accountForm" label-width="100px">
        <el-form-item label="当前账号">
          <el-input v-model="accountForm.oldAccount" disabled />
        </el-form-item>
        <el-form-item label="新账号">
          <el-input
            v-model="accountForm.newAccount"
            placeholder="请输入新账号"
            type="number"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeAccountDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmChangeAccount" :loading="submitting">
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
import { getEmployeeList, deleteEmployee } from '../../api/employee'
import { updateEmployeeAccount } from '../../api/admin'

const router = useRouter()
const loading = ref(false)
const employeeList = ref([])
const changeAccountDialog = ref(false)
const submitting = ref(false)
const accountForm = ref({
  oldAccount: null,
  newAccount: null
})

const loadEmployees = async () => {
  loading.value = true
  try {
    const res = await getEmployeeList()
    if (res.success) {
      employeeList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载员工列表失败')
  } finally {
    loading.value = false
  }
}

const handleEdit = (row) => {
  router.push(`/admin/employees/edit/${row.employeeAccount}`)
}

const handleChangeAccount = (row) => {
  accountForm.value = {
    oldAccount: row.employeeAccount,
    newAccount: null
  }
  changeAccountDialog.value = true
}

const confirmChangeAccount = async () => {
  if (!accountForm.value.newAccount) {
    ElMessage.warning('请输入新账号')
    return
  }
  
  if (accountForm.value.newAccount === accountForm.value.oldAccount) {
    ElMessage.warning('新账号与当前账号相同')
    return
  }
  
  submitting.value = true
  try {
    const res = await updateEmployeeAccount(
      accountForm.value.oldAccount,
      accountForm.value.newAccount
    )
    
    if (res.success) {
      ElMessage.success('账号修改成功')
      changeAccountDialog.value = false
      loadEmployees()
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (error) {
    ElMessage.error('修改失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除员工 ${row.employeeName} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteEmployee(row.employeeAccount)
    ElMessage.success('删除成功')
    loadEmployees()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadEmployees()
})
</script>

<style scoped>
.employee-list {
  width: 100%;
}

.cert-cell {
  display: flex;
  align-items: center;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.employee-skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.employee-skeleton-row {
  padding: 14px 0;
  border-bottom: 1px solid var(--el-border-color-light);
}

.employee-skeleton-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.employee-skeleton-content {
  display: grid;
  grid-template-columns: 1.1fr .9fr .6fr .6fr 1.2fr .9fr 1.3fr .8fr 1fr 160px;
  gap: 12px;
  align-items: center;
}

@media (max-width: 992px) {
  .employee-skeleton-content {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .card-header {
    gap: 12px;
    flex-direction: column;
    align-items: flex-start;
  }

  .employee-skeleton-content {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
