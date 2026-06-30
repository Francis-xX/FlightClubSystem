<template>
  <div class="class-add">
    <el-card>
      <template #header>
        <h3>添加课程</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="课程名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入课程名称" />
        </el-form-item>
        
        <el-form-item label="教练" prop="classTeacher">
          <el-input v-model="form.classTeacher" placeholder="请输入教练姓名" />
        </el-form-item>
        
        <el-form-item label="上课时间" prop="classTime">
          <el-input v-model="form.classTime" placeholder="例如: 周一 18:00-19:00" />
        </el-form-item>
        
        <el-form-item label="课程容量" prop="classCapacity">
          <el-input-number v-model="form.classCapacity" :min="1" :max="100" />
        </el-form-item>
        
        <el-form-item label="课程描述" prop="classDescription">
          <el-input
            v-model="form.classDescription"
            type="textarea"
            :rows="4"
            placeholder="请输入课程描述"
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
import { addClass } from '../../api/class'

const router = useRouter()
const formRef = ref(null)

const form = reactive({
  className: '',
  classTeacher: '',
  classTime: '',
  classCapacity: 20,
  classDescription: '',
  classEnrolled: 0
})

const rules = {
  className: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  classTeacher: [{ required: true, message: '请输入教练姓名', trigger: 'blur' }],
  classTime: [{ required: true, message: '请输入上课时间', trigger: 'blur' }],
  classCapacity: [{ required: true, message: '请输入课程容量', trigger: 'blur' }]
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await addClass(form)
    ElMessage.success('添加成功')
    router.push('/admin/classes')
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
.class-add {
  width: 100%;
}
</style>
