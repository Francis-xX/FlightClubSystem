<template>
  <div class="class-edit">
    <el-card>
      <template #header>
        <h3>编辑课程</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        v-loading="loading"
      >
        <el-form-item label="课程ID">
          <el-input v-model="form.classId" disabled />
        </el-form-item>
        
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
        
        <el-form-item label="已报名人数">
          <el-input-number v-model="form.classEnrolled" disabled />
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
          <el-button type="primary" @click="handleSubmit">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getClassList, updateClass } from '../../api/class'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  classId: '',
  className: '',
  classTeacher: '',
  classTime: '',
  classCapacity: 20,
  classEnrolled: 0,
  classDescription: ''
})

const rules = {
  className: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  classTeacher: [{ required: true, message: '请输入教练姓名', trigger: 'blur' }],
  classTime: [{ required: true, message: '请输入上课时间', trigger: 'blur' }],
  classCapacity: [{ required: true, message: '请输入课程容量', trigger: 'blur' }]
}

const loadClass = async () => {
  loading.value = true
  try {
    const res = await getClassList()
    if (res.success) {
      const classItem = res.data.find(c => c.classId == route.params.id)
      if (classItem) {
        Object.assign(form, classItem)
      }
    }
  } catch (error) {
    ElMessage.error('加载课程信息失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await updateClass(form.classId, form)
    ElMessage.success('保存成功')
    router.push('/admin/classes')
  } catch (error) {
    if (error !== false) {
      ElMessage.error('保存失败')
    }
  }
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  loadClass()
})
</script>

<style scoped>
.class-edit {
  width: 100%;
}
</style>
