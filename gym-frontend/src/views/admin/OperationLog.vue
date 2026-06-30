<template>
  <div class="audit-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">操作日志审计</h1>
        <p class="page-subtitle">追踪系统关键操作记录，确保数据安全可溯源</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Delete" plain @click="handleClearAll">清空日志</el-button>
        <el-button type="primary" :icon="Refresh" @click="loadLogs">刷新</el-button>
      </div>
    </div>

    <div class="stat-row">
      <div class="stat-card stat-total">
        <div class="stat-icon"><el-icon :size="26"><List /></el-icon></div>
        <div class="stat-info">
          <span class="stat-num">{{ total }}</span>
          <span class="stat-label">总记录数</span>
        </div>
      </div>
      <div class="stat-card stat-success">
        <div class="stat-icon"><el-icon :size="26"><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-num">{{ successCount }}</span>
          <span class="stat-label">成功操作</span>
        </div>
      </div>
      <div class="stat-card stat-fail">
        <div class="stat-icon"><el-icon :size="26"><CircleClose /></el-icon></div>
        <div class="stat-info">
          <span class="stat-num">{{ failCount }}</span>
          <span class="stat-label">失败操作</span>
        </div>
      </div>
      <div class="stat-card stat-modules">
        <div class="stat-icon"><el-icon :size="26"><Grid /></el-icon></div>
        <div class="stat-info">
          <span class="stat-num">{{ moduleCount }}</span>
          <span class="stat-label">涉及模块</span>
        </div>
      </div>
    </div>

    <el-card class="filter-card" shadow="never">
      <el-form :model="filters" inline label-width="70px">
        <el-form-item label="操作人">
          <el-input v-model="filters.operator" placeholder="搜索操作人" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="功能模块">
          <el-select v-model="filters.module" placeholder="全部模块" clearable style="width:140px">
            <el-option v-for="m in MODULE_OPTIONS" :key="m" :label="m" :value="m" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作结果">
          <el-select v-model="filters.result" placeholder="全部" clearable style="width:110px">
            <el-option label="成功" value="success" />
            <el-option label="失败" value="fail" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="filters.startDate" type="date" placeholder="开始日期"
            value-format="YYYY-MM-DD" style="width:145px" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="filters.endDate" type="date" placeholder="结束日期"
            value-format="YYYY-MM-DD" style="width:145px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template v-if="loading">
        <div class="log-skeleton-list">
          <div v-for="item in 6" :key="`log-skeleton-${item}`" class="log-skeleton-row">
            <el-skeleton animated>
              <template #template>
                <div class="log-skeleton-content">
                  <el-skeleton-item variant="text" style="width: 48px" />
                  <div class="log-skeleton-operator">
                    <el-skeleton-item variant="circle" style="width: 28px; height: 28px" />
                    <el-skeleton-item variant="text" style="width: 72px" />
                  </div>
                  <el-skeleton-item variant="text" style="width: 84px" />
                  <el-skeleton-item variant="text" style="width: 96px" />
                  <el-skeleton-item variant="text" style="width: 110px" />
                  <el-skeleton-item variant="text" style="width: 160px" />
                  <el-skeleton-item variant="text" style="width: 110px" />
                  <el-skeleton-item variant="text" style="width: 64px" />
                  <el-skeleton-item variant="text" style="width: 138px" />
                  <el-skeleton-item variant="button" style="width: 44px; height: 28px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>
      </template>
      <template v-else>
        <el-table :data="logs" stripe style="width:100%"
          :row-class-name="rowClassName" table-layout="auto">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="operator" label="操作人" min-width="120">
            <template #default="{ row }">
              <div class="operator-cell">
                <span class="operator-avatar">{{ row.operator?.charAt(0)?.toUpperCase() }}</span>
                <span>{{ row.operator }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="module" label="功能模块" min-width="110">
            <template #default="{ row }">
              <el-tag :type="moduleTagType(row.module)" size="small" effect="light">{{ row.module }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="action" label="操作动作" min-width="130" />
          <el-table-column prop="target" label="操作对象" min-width="130" show-overflow-tooltip />
          <el-table-column prop="detail" label="详情说明" min-width="200" show-overflow-tooltip />
          <el-table-column prop="ipAddress" label="IP地址" min-width="130" />
          <el-table-column prop="result" label="结果" width="80">
            <template #default="{ row }">
              <el-tag :type="row.result === 'success' ? 'success' : 'danger'" size="small">
                {{ row.result === 'success' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="操作时间" min-width="165" sortable />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="danger" text @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadLogs"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  Delete, Refresh, Search, RefreshLeft,
  List, CircleCheck, CircleClose, Grid
} from '@element-plus/icons-vue'
import { getOperationLogs, deleteOperationLog, clearOperationLogs } from '../../api/operationLog'

const MODULE_OPTIONS = ['会员管理', '员工管理', '充值管理', '课程管理', '器材管理', '续费提醒']
const MODULE_TAG_MAP = {
  '会员管理': 'primary', '员工管理': 'warning', '充值管理': 'success',
  '课程管理': 'info', '器材管理': '', '续费提醒': 'danger'
}

const loading = ref(false)
const logs = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)
const filters = ref({ operator: '', module: '', result: '', startDate: '', endDate: '' })

const successCount = computed(() => logs.value.filter(l => l.result === 'success').length)
const failCount = computed(() => logs.value.filter(l => l.result === 'fail').length)
const moduleCount = computed(() => new Set(logs.value.map(l => l.module)).size)
const moduleTagType = (mod) => MODULE_TAG_MAP[mod] ?? 'info'
const rowClassName = ({ row }) => row.result === 'fail' ? 'row-fail' : ''

async function loadLogs() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      operator: filters.value.operator || undefined,
      module: filters.value.module || undefined,
      result: filters.value.result || undefined,
      startDate: filters.value.startDate || undefined,
      endDate: filters.value.endDate || undefined
    }
    const res = await getOperationLogs(params)
    if (res.success) {
      logs.value = res.data.list || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch {
    ElMessage.error('请求失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadLogs()
}

function handleReset() {
  filters.value = { operator: '', module: '', result: '', startDate: '', endDate: '' }
  page.value = 1
  loadLogs()
}

function handleSizeChange(val) {
  pageSize.value = val
  page.value = 1
  loadLogs()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除该条日志记录（ID: ${row.id}）？`, '删除确认', {
    confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning'
  })
  const res = await deleteOperationLog(row.id)
  if (res.success) {
    ElMessage.success('删除成功')
    loadLogs()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

async function handleClearAll() {
  await ElMessageBox.confirm('此操作将清空全部操作日志，不可恢复！确定继续吗？', '危险操作', {
    confirmButtonText: '确认清空', cancelButtonText: '取消', type: 'error'
  })
  const res = await clearOperationLogs()
  if (res.success) {
    ElMessage.success('日志已清空')
    loadLogs()
  } else {
    ElMessage.error(res.message || '清空失败')
  }
}

onMounted(() => loadLogs())
</script>

<style scoped>
.audit-page { max-width: 1500px; margin: 0 auto; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 1.5rem; }
.header-left .page-title { font-size: 1.75rem; font-weight: 700; margin: 0; color: var(--text-primary); }
.header-left .page-subtitle { margin: 0.25rem 0 0; color: var(--text-secondary); font-size: 0.875rem; }
.header-actions { display: flex; gap: 10px; }

.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 1.25rem; }
.stat-card {
  display: flex; align-items: center; gap: 14px;
  padding: 18px 22px; border-radius: 14px;
  background: var(--bg-white); border: 1px solid var(--border-color);
  transition: box-shadow 0.2s;
}
.stat-card:hover { box-shadow: 0 4px 18px rgba(0,0,0,0.08); }
.stat-icon { width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-total .stat-icon { background: rgba(99,102,241,0.12); color: #6366f1; }
.stat-success .stat-icon { background: rgba(16,185,129,0.12); color: #10b981; }
.stat-fail .stat-icon { background: rgba(239,68,68,0.12); color: #ef4444; }
.stat-modules .stat-icon { background: rgba(245,158,11,0.12); color: #f59e0b; }
.stat-info { display: flex; flex-direction: column; }
.stat-num { font-size: 1.7rem; font-weight: 700; line-height: 1.1; color: var(--text-primary); }
.stat-label { font-size: 0.8rem; color: var(--text-secondary); margin-top: 2px; }

.filter-card { margin-bottom: 1.25rem; border-radius: 12px; }
.filter-card :deep(.el-card__body) { padding: 16px 20px 4px; }

.table-card { border-radius: 12px; overflow: hidden; }
.log-skeleton-list { display: flex; flex-direction: column; gap: 12px; }
.log-skeleton-row { padding: 14px 0; border-bottom: 1px solid var(--el-border-color-light); }
.log-skeleton-row:last-child { border-bottom: none; padding-bottom: 0; }
.log-skeleton-content {
  display: grid;
  grid-template-columns: 48px 120px 96px 110px 120px 180px 120px 72px 150px 44px;
  gap: 12px;
  align-items: center;
}
.log-skeleton-operator { display: flex; align-items: center; gap: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; padding: 16px 0 4px; }

.operator-cell { display: flex; align-items: center; gap: 8px; }
.operator-avatar {
  width: 28px; height: 28px; border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white; font-size: 12px; font-weight: 700;
  display: inline-flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}

:deep(.row-fail td) { background: rgba(239, 68, 68, 0.04) !important; }

@media (max-width: 900px) {
  .stat-row { grid-template-columns: repeat(2, 1fr); }
  .log-skeleton-content { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 560px) {
  .stat-row { grid-template-columns: 1fr; }
  .page-header { flex-direction: column; align-items: flex-start; gap: 12px; }
  .header-actions { width: 100%; flex-wrap: wrap; }
  .log-skeleton-content { grid-template-columns: repeat(2, 1fr); }
}
</style>
