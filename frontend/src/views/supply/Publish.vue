<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">发布水产供应</h1>
      <p class="page-subtitle">填写供应信息，让采购商快速找到您</p>
    </div>

    <el-card style="max-width:800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="供应标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：湛江新鲜南美白对虾 每日捕捞" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="水产品类" prop="category">
          <el-radio-group v-model="form.category">
            <el-radio-button value="SHRIMP">🦐 虾类</el-radio-button>
            <el-radio-button value="FISH">🐟 鱼类</el-radio-button>
            <el-radio-button value="OYSTER">🦪 蚝类</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="具体品种" prop="variety">
          <el-input v-model="form.variety" placeholder="如：南美白对虾、罗非鱼、程村蚝" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="form.unit" style="width:100%">
                <el-option label="斤" value="斤" />
                <el-option label="公斤" value="公斤" />
                <el-option label="吨" value="吨" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="单价(元)" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="产地">
          <el-select v-model="form.origin" placeholder="请选择产地" style="width:100%">
            <el-option label="湛江" value="湛江" />
            <el-option label="茂名" value="茂名" />
            <el-option label="阳江" value="阳江" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="方便采购商联系您" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="5"
            placeholder="请描述产品规格、品质、供货能力等详细信息" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            发布供应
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
import { publishSupply } from '@/api/supply'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  category: 'SHRIMP',
  variety: '',
  quantity: null,
  price: null,
  unit: '斤',
  origin: '',
  contactPhone: '',
  description: '',
})

const rules = {
  title: [{ required: true, message: '请输入供应标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择品类', trigger: 'change' }],
  variety: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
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
    await publishSupply(form)
    ElMessage.success('供应信息发布成功！系统正在为您智能匹配采购需求')
    router.push('/supply')
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
  }
}
</script>
