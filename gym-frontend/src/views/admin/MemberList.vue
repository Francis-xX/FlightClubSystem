<template>
  <div class="member-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员列表</span>
          <el-button type="primary" @click="router.push('/admin/members/add')">
            <el-icon><Plus /></el-icon>
            添加会员
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="会员账号">
          <el-input
            v-model="searchForm.memberAccount"
            placeholder="请输入会员账号"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <template v-if="loading">
        <div class="member-skeleton-list">
          <div v-for="item in 6" :key="`member-skeleton-${item}`" class="member-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="member-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="text" style="width: 10%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 8%" />
                  <el-skeleton-item variant="text" style="width: 14%" />
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="text" style="width: 12%" />
                  <el-skeleton-item variant="button" style="width: 120px; height: 32px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table
          :data="memberList"
          style="width: 100%"
        >
          <el-table-column prop="memberAccount" label="会员账号" width="120" />
          <el-table-column prop="memberName" label="姓名" width="100" />
          <el-table-column prop="memberGender" label="性别" width="80">
            <template #default="{ row }">
              {{ row.memberGender === '男' ? '男' : '女' }}
            </template>
          </el-table-column>
          <el-table-column prop="memberAge" label="年龄" width="80" />
          <el-table-column prop="memberPhone" label="电话" width="130" />
          <el-table-column prop="cardClass" label="会员卡类型" width="120">
            <template #default="{ row }">
              {{ cardClassLabel(row.cardClass) }}
            </template>
          </el-table-column>
          <el-table-column prop="cardBeginDate" label="办卡时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.cardBeginDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="cardExpireDate" label="到期时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.cardExpireDate) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.cardExpireDate)">
                {{ getStatus(row.cardExpireDate) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="180">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="handleEdit(row)"
              >
                编辑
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
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMemberList, deleteMember } from '../../api/member'

const router = useRouter()
const loading = ref(false)
const memberList = ref([])

const searchForm = reactive({
  memberAccount: ''
})

const loadMembers = async () => {
  loading.value = true
  try {
    const res = await getMemberList()
    if (res.success) {
      memberList.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载会员列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadMembers()
}

const handleReset = () => {
  searchForm.memberAccount = ''
  loadMembers()
}

const handleEdit = (row) => {
  router.push(`/admin/members/edit/${row.memberAccount}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除会员 ${row.memberName} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteMember(row.memberAccount)
    ElMessage.success('删除成功')
    loadMembers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const cardClassLabel = (val) => {
  const map = { '1': '月卡', '2': '季卡', '3': '年卡', '月卡': '月卡', '季卡': '季卡', '年卡': '年卡' }
  return map[val] || val || '-'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

const getStatus = (expireDate) => {
  if (!expireDate) return '未知'
  const now = new Date()
  const expire = new Date(expireDate)
  const days = Math.floor((expire - now) / (1000 * 60 * 60 * 24))
  
  if (days < 0) return '已过期'
  if (days <= 30) return '即将到期'
  return '正常'
}

const getStatusType = (expireDate) => {
  if (!expireDate) return 'info'
  const now = new Date()
  const expire = new Date(expireDate)
  const days = Math.floor((expire - now) / (1000 * 60 * 60 * 24))
  
  if (days < 0) return 'danger'
  if (days <= 30) return 'warning'
  return 'success'
}

onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.member-list {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.member-skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.member-skeleton-row {
  padding: 14px 0;
  border-bottom: 1px solid var(--el-border-color-light);
}

.member-skeleton-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.member-skeleton-content {
  display: grid;
  grid-template-columns: 1.1fr .9fr .6fr .6fr 1.2fr 1fr 1fr 1fr 120px;
  gap: 12px;
  align-items: center;
}

@media (max-width: 992px) {
  .member-skeleton-content {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .card-header {
    gap: 12px;
    flex-direction: column;
    align-items: flex-start;
  }

  .member-skeleton-content {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
