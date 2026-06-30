<template>
  <div class="member-add">
    <el-card>
      <template #header>
        <h3>添加会员</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="会员账号" prop="memberAccount">
          <el-input v-model.number="form.memberAccount" placeholder="请输入会员账号" />
        </el-form-item>
        
        <el-form-item label="密码" prop="memberPassword">
          <el-input v-model="form.memberPassword" type="password" placeholder="请输入密码" />
        </el-form-item>
        
        <el-form-item label="姓名" prop="memberName">
          <el-input v-model="form.memberName" placeholder="请输入姓名" />
        </el-form-item>
        
        <el-form-item label="性别" prop="memberGender">
          <el-radio-group v-model="form.memberGender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="年龄" prop="memberAge">
          <el-input-number v-model="form.memberAge" :min="1" :max="150" />
        </el-form-item>
        
        <el-form-item label="身高(cm)" prop="memberHeight">
          <el-input-number v-model="form.memberHeight" :min="1" :max="300" />
        </el-form-item>
        
        <el-form-item label="体重(kg)" prop="memberWeight">
          <el-input-number v-model="form.memberWeight" :min="1" :max="500" />
        </el-form-item>
        
        <el-form-item label="电话" prop="memberPhone">
          <el-input v-model="form.memberPhone" placeholder="请输入电话号码" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="办卡时间" prop="cardTime">
          <el-date-picker
            v-model="form.cardTime"
            type="date"
            placeholder="选择办卡时间"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        
        <el-form-item label="会员卡类型" prop="cardClass">
          <el-select v-model="form.cardClass" placeholder="请选择会员卡类型">
            <el-option label="月卡" :value="1" />
            <el-option label="季卡" :value="2" />
            <el-option label="年卡" :value="3" />
          </el-select>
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
import { addMember } from '../../api/member'

const router = useRouter()
const formRef = ref(null)

const form = reactive({
  memberAccount: '',
  memberPassword: '',
  memberName: '',
  memberGender: '男',
  memberAge: null,
  memberHeight: null,
  memberWeight: null,
  memberPhone: '',
  email: '',
  cardTime: '',
  cardClass: null
})

const rules = {
  memberAccount: [{ required: true, message: '请输入会员账号', trigger: 'blur' }],
  memberPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  memberName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  memberPhone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  cardTime: [{ required: true, message: '请选择办卡时间', trigger: 'change' }],
  cardClass: [{ required: true, message: '请选择会员卡类型', trigger: 'change' }]
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    // 将 cardTime 映射为后端期望的 cardBeginDate 字段
    const payload = {
      ...form,
      cardBeginDate: form.cardTime,
      cardTime: undefined
    }
    await addMember(payload)
    ElMessage.success('添加成功')
    router.push('/admin/members')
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
.member-add {
  width: 100%;
}
</style>
