<template>
  <div class="equipment-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>器材列表</span>
          <el-button type="primary" @click="router.push('/admin/equipment/add')">
            <el-icon><Plus /></el-icon>
            添加器材
          </el-button>
        </div>
      </template>
      
      <!-- 器材状态统计 -->
      <div class="statistics-cards">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card stat-total">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon :size="40"><Box /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-label">器材总数</div>
                  <div class="stat-value">{{ statistics.total }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card stat-normal">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon :size="40"><CircleCheck /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-label">正常</div>
                  <div class="stat-value">{{ statistics.normal }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card stat-maintenance">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon :size="40"><Tools /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-label">维修中</div>
                  <div class="stat-value">{{ statistics.maintenance }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card stat-scrapped">
              <div class="stat-content">
                <div class="stat-icon">
                  <el-icon :size="40"><Delete /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-label">报废</div>
                  <div class="stat-value">{{ statistics.scrapped }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <el-table
        :data="equipmentList"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="equipmentId" label="器材ID" width="100" />
        <el-table-column prop="equipmentName" label="器材名称" width="150" />
        <el-table-column prop="equipmentType" label="类型" width="120" />
        <el-table-column prop="normalQuantity" label="正常" width="100">
          <template #default="{ row }">
            <el-tag type="success">{{ row.normalQuantity || 0 }}个</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceQuantity" label="维修中" width="100">
          <template #default="{ row }">
            <el-tag type="warning">{{ row.maintenanceQuantity || 0 }}个</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="scrappedQuantity" label="报废" width="100">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.scrappedQuantity || 0 }}个</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="equipmentLocation" label="位置" width="150" />
        <el-table-column prop="equipmentPurchaseDate" label="购买日期" width="120" />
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
    </el-card>

    <!-- 修改ID对话框 -->
    <el-dialog
      v-model="changeIdDialog"
      title="修改器材ID"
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Box, CircleCheck, Tools, Delete } from '@element-plus/icons-vue'
import { getEquipmentList, deleteEquipment } from '../../api/equipment'
import { updateEquipmentId } from '../../api/admin'

const router = useRouter()
const loading = ref(false)
const equipmentList = ref([])
const changeIdDialog = ref(false)
const submitting = ref(false)
const idForm = ref({
  oldId: null,
  newId: null
})

const loadEquipment = async () => {
  loading.value = true
  try {
    const res = await getEquipmentList()
    if (res.success) {
      equipmentList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载器材列表失败')
  } finally {
    loading.value = false
  }
}

// 计算统计数据
const statistics = computed(() => {
  const stats = {
    total: 0,
    normal: 0,
    maintenance: 0,
    scrapped: 0
  }
  
  equipmentList.value.forEach(item => {
    const normal = item.normalQuantity || 0
    const maintenance = item.maintenanceQuantity || 0
    const scrapped = item.scrappedQuantity || 0
    
    stats.normal += normal
    stats.maintenance += maintenance
    stats.scrapped += scrapped
    stats.total += normal + maintenance + scrapped
  })
  
  return stats
})

const handleEdit = (row) => {
  router.push(`/admin/equipment/edit/${row.equipmentId}`)
}

const handleChangeId = (row) => {
  idForm.value = {
    oldId: row.equipmentId,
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
    const res = await updateEquipmentId(
      idForm.value.oldId,
      idForm.value.newId
    )
    
    if (res.success) {
      ElMessage.success('ID修改成功')
      changeIdDialog.value = false
      loadEquipment()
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
      `确定要删除器材 ${row.equipmentName} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteEquipment(row.equipmentId)
    ElMessage.success('删除成功')
    loadEquipment()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadEquipment()
})
</script>

<style scoped>
.equipment-list {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistics-cards {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  border-radius: 12px;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

/* 总数卡片 - 蓝色 */
.stat-total .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-total .stat-value {
  color: #667eea;
}

/* 正常卡片 - 绿色 */
.stat-normal .stat-icon {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
}

.stat-normal .stat-value {
  color: #67c23a;
}

/* 维修中卡片 - 橙色 */
.stat-maintenance .stat-icon {
  background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%);
  color: white;
}

.stat-maintenance .stat-value {
  color: #e6a23c;
}

/* 报废卡片 - 红色 */
.stat-scrapped .stat-icon {
  background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%);
  color: white;
}

.stat-scrapped .stat-value {
  color: #f56c6c;
}
</style>
