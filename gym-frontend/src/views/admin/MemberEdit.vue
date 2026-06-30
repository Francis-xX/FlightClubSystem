<template>
  <div class="member-edit">
    <el-card>
      <template #header>
        <h3>编辑会员</h3>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        v-loading="loading"
      >
        <el-form-item label="会员账号">
          <el-input v-model="form.memberAccount" disabled />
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
        
        <el-form-item label="会员卡类型" prop="cardClass">
          <el-select v-model="form.cardClass" placeholder="请选择会员卡类型">
            <el-option label="月卡" value="月卡" />
            <el-option label="季卡" value="季卡" />
            <el-option label="半年卡" value="半年卡" />
            <el-option label="年卡" value="年卡" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="会员卡开始日期" prop="cardBeginDate">
          <el-date-picker
            v-model="form.cardBeginDate"
            type="date"
            placeholder="选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        
        <el-form-item label="会员卡到期日期" prop="cardExpireDate">
          <el-date-picker
            v-model="form.cardExpireDate"
            type="date"
            placeholder="选择到期日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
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
import { getMemberByAccount, updateMember } from '../../api/member'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  memberAccount: '',
  memberName: '',
  memberGender: '男',
  memberAge: null,
  memberHeight: null,
  memberWeight: null,
  memberPhone: '',
  email: '',
  cardClass: '',
  cardBeginDate: '',
  cardExpireDate: ''
})

const rules = {
  memberName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  memberPhone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
}

const loadMember = async () => {
  loading.value = true
  try {
    const res = await getMemberByAccount(route.params.id)
    if (res.success) {
      Object.assign(form, res.data)
    }
  } catch (error) {
    ElMessage.error('加载会员信息失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await updateMember(form.memberAccount, form)
    ElMessage.success('保存成功')
    router.push('/admin/members')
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
  loadMember()
})
</script>

<style scoped>
.member-edit {
  width: 100%;
}
</style>
