<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">发布采购需求</h1>
      <p class="page-subtitle">发布需求信息，系统将智能匹配优质供应商</p>
    </div>

    <el-card style="max-width:800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="需求标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：急求南美白对虾 30-40头规格" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="水产品类" prop="category">
          <el-radio-group v-model="form.category">
            <el-radio-button value="SHRIMP">🦐 虾类</el-radio-button>
            <el-radio-button value="FISH">🐟 鱼类</el-radio-button>
            <el-radio-button value="OYSTER">🦪 蚝类</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="期望品种">
          <el-input v-model="form.variety" placeholder="如：南美白对虾（可留空表示不限）" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="需求数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位">
              <el-select v-model="form.unit" style="width:100%">
                <el-option label="斤" value="斤" />
                <el-option label="公斤" value="公斤" />
                <el-option label="吨" value="吨" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最低接受价">
              <el-input-number v-model="form.priceMin" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高接受价">
              <el-input-number v-model="form.priceMax" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="方便供应商联系您" />
        </el-form-item>
        <el-form-item label="需求描述">
          <el-input v-model="form.description" type="textarea" :rows="5"
            placeholder="请描述质量要求、交货方式、结算方式等" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            发布需求
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publishDemand } from '@/api/demand'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  category: 'SHRIMP',
  variety: '',
  quantity: null,
  priceMin: null,
  priceMax: null,
  unit: '斤',
  contactPhone: '',
  description: '',
})

const rules = {
  title: [{ required: true, message: '请输入需求标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择品类', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await publishDemand(form)
    ElMessage.success('需求信息发布成功！系统正在为您智能匹配供应商')
    router.push('/demand')
  } catch (e) { /* handled */ } finally {
    submitting.value = false
  }
}
</script>
