<template>
  <div class="equipment-add">
    <el-card>
      <template #header>
        <h3>添加器材</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="器材名称" prop="equipmentName">
          <el-input v-model="form.equipmentName" placeholder="请输入器材名称" />
        </el-form-item>
        
        <el-form-item label="器材类型" prop="equipmentType">
          <el-select v-model="form.equipmentType" placeholder="请选择器材类型">
            <el-option label="有氧器材" value="有氧器材" />
            <el-option label="力量器材" value="力量器材" />
            <el-option label="自由重量" value="自由重量" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="正常数量" prop="normalQuantity">
          <el-input-number v-model="form.normalQuantity" :min="0" :max="10000" />
        </el-form-item>
        
        <el-form-item label="维修中数量" prop="maintenanceQuantity">
          <el-input-number v-model="form.maintenanceQuantity" :min="0" :max="10000" />
        </el-form-item>
        
        <el-form-item label="报废数量" prop="scrappedQuantity">
          <el-input-number v-model="form.scrappedQuantity" :min="0" :max="10000" />
        </el-form-item>
        
        <el-form-item label="位置" prop="equipmentLocation">
          <el-input v-model="form.equipmentLocation" placeholder="请输入器材位置" />
        </el-form-item>
        
        <el-form-item label="购买日期" prop="equipmentPurchaseDate">
          <el-date-picker
            v-model="form.equipmentPurchaseDate"
            type="date"
            placeholder="选择购买日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        
        <el-form-item label="备注" prop="equipmentNotes">
          <el-input
            v-model="form.equipmentNotes"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">提交</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addEquipment } from '../../api/equipment'

const router = useRouter()
const formRef = ref(null)

const form = reactive({
  equipmentName: '',
  equipmentType: '',
  normalQuantity: 0,
  maintenanceQuantity: 0,
  scrappedQuantity: 0,
  equipmentLocation: '',
  equipmentPurchaseDate: '',
  equipmentNotes: ''
})

const rules = {
  equipmentName: [{ required: true, message: '请输入器材名称', trigger: 'blur' }],
  equipmentType: [{ required: true, message: '请选择器材类型', trigger: 'change' }],
  equipmentLocation: [{ required: true, message: '请输入位置', trigger: 'blur' }]
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await addEquipment(form)
    ElMessage.success('添加成功')
    router.push('/admin/equipment')
  } catch (error) {
    if (error !== false) {
      ElMessage.error('添加失败')
    }
  }
}

const handleCancel = () => {
  router.back()
}
</script>

<style scoped>
.equipment-add {
  width: 100%;
}
</style>
