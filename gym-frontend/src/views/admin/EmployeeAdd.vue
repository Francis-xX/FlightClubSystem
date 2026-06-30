<template>
  <div class="employee-add">
    <el-card>
      <template #header>
        <h3>添加员工</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="员工姓名" prop="employeeName">
          <el-input v-model="form.employeeName" placeholder="请输入员工姓名" />
        </el-form-item>
        
        <el-form-item label="密码" prop="employeePassword">
          <el-input v-model="form.employeePassword" type="password" placeholder="默认密码为123456" />
        </el-form-item>
        
        <el-form-item label="性别" prop="employeeGender">
          <el-radio-group v-model="form.employeeGender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="年龄" prop="employeeAge">
          <el-input-number v-model="form.employeeAge" :min="18" :max="70" />
        </el-form-item>
        
        <el-form-item label="电话" prop="employeePhone">
          <el-input v-model="form.employeePhone" placeholder="请输入电话号码" />
        </el-form-item>
        
        <el-form-item label="职位" prop="staff">
          <el-select v-model="form.staff" placeholder="请选择职位">
            <el-option label="健身教练" value="健身教练" />
            <el-option label="前台" value="前台" />
            <el-option label="销售" value="销售" />
            <el-option label="保洁员" value="保洁员" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="薪资" prop="salary">
          <el-input-number v-model="form.salary" :min="0" :max="100000" :precision="2" :step="100" />
          <span style="margin-left: 10px;">元/月</span>
        </el-form-item>
        
        <el-form-item label="入职时间" prop="entryTime">
          <el-date-picker
            v-model="form.entryTime"
            type="date"
            placeholder="选择入职时间"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        
        <el-form-item label="备注" prop="employeeMessage">
          <el-input
            v-model="form.employeeMessage"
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
import { addEmployee } from '../../api/employee'

const router = useRouter()
const formRef = ref(null)

const form = reactive({
  employeeName: '',
  employeePassword: '123456',
  employeeGender: '男',
  employeeAge: null,
  employeePhone: '',
  staff: '',
  salary: null,
  entryTime: '',
  employeeMessage: ''
})

const rules = {
  employeeName: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  employeePhone: [{ required: true, message: '请输入电话号码', trigger: 'blur' }],
  staff: [{ required: true, message: '请选择职位', trigger: 'change' }],
  salary: [{ required: true, message: '请输入薪资', trigger: 'blur' }],
  entryTime: [{ required: true, message: '请选择入职时间', trigger: 'change' }]
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await addEmployee(form)
    ElMessage.success('添加成功')
    router.push('/admin/employees')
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
.employee-add {
  width: 100%;
}
</style>
