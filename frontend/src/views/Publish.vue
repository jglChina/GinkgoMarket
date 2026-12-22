<template>
  <div class="publish-page">
    <el-card shadow="never" class="publish-card">
      <template #header>
        <span class="card-title">发布闲置商品</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <!-- 标题 -->
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：二手 iPad Air 5 64G"
                    maxlength="64" show-word-limit />
        </el-form-item>

        <!-- 分类 + 成色 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品成色" prop="itemCondition">
              <el-select v-model="form.itemCondition" style="width: 100%">
                <el-option v-for="(label, val) in CONDITION_MAP" :key="val"
                           :label="label" :value="Number(val)" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 价格 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="售价" prop="price">
              <el-input-number v-model="form.price" :min="0.01" :precision="2"
                               :controls="false" placeholder="元" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2"
                               :controls="false" placeholder="选填" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 交易地点 -->
        <el-form-item label="交易地点">
          <el-input v-model="form.tradeLocation" placeholder="例如：图书馆门口（选填）" maxlength="64" />
        </el-form-item>

        <!-- 商品描述 -->
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="2000"
                    show-word-limit placeholder="介绍一下商品的使用情况、配件等（选填）" />
        </el-form-item>

        <!-- 图片上传 -->
        <el-form-item label="商品图片" required>
          <div class="upload-wrap">
            <el-upload
              :show-file-list="false"
              :http-request="handleUpload"
              :before-upload="beforeUpload"
              accept="image/*"
              multiple
            >
              <el-button type="primary" plain :loading="uploading">上传图片</el-button>
            </el-upload>
            <span class="upload-tip">支持 jpg / jpeg / png / gif / webp，单张不超过 5MB，最多 5 张，第一张作为封面</span>
          </div>

          <!-- 已上传图片预览 -->
          <div v-if="imageUrls.length" class="image-list">
            <div v-for="(url, idx) in imageUrls" :key="url" class="image-item">
              <img :src="url" class="image-preview" />
              <el-tag v-if="idx === 0" size="small" class="cover-tag">封面</el-tag>
              <el-icon class="remove-icon" @click="removeImage(idx)"><CircleCloseFilled /></el-icon>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
            发布商品
          </el-button>
          <el-button size="large" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const CONDITION_MAP = {
  1: '全新',
  2: '几乎全新',
  3: '轻微使用痕迹',
  4: '明显使用痕迹'
}

const formRef = ref()
const submitting = ref(false)
const uploading = ref(false)

const categories = ref([])
const imageUrls = ref([])

const form = reactive({
  title: '',
  categoryId: null,
  itemCondition: 2,
  price: null,
  originalPrice: null,
  tradeLocation: '',
  description: ''
})

const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { max: 64, message: '标题最多 64 个字', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  itemCondition: [{ required: true, message: '请选择商品成色', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'change' }]
}

// 上传前校验：类型、大小、数量
const beforeUpload = file => {
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('只能上传图片文件')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('单张图片不能超过 5MB')
    return false
  }
  if (imageUrls.value.length >= 5) {
    ElMessage.warning('最多上传 5 张图片')
    return false
  }
  return true
}

// 自定义上传：把文件包装成 FormData 发给后端上传接口
const handleUpload = async ({ file }) => {
  const formData = new FormData()
  // 字段名 file 必须和后端 @RequestParam("file") 一致
  formData.append('file', file)

  uploading.value = true
  try {
    // 响应拦截器返回 data，即图片访问路径：/upload/xxx.png
    const url = await request.post('/file/upload', formData)
    imageUrls.value.push(url)
  } finally {
    uploading.value = false
  }
}

const removeImage = idx => {
  imageUrls.value.splice(idx, 1)
}

const handleSubmit = async () => {
  // 1. 表单校验
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  // 2. 至少一张图片
  if (imageUrls.value.length === 0) {
    ElMessage.warning('请至少上传一张商品图片')
    return
  }

  submitting.value = true
  try {
    // 3. 调用发布接口
    await request.post('/product/create', {
      title: form.title,
      description: form.description,
      price: form.price,
      originalPrice: form.originalPrice,
      categoryId: form.categoryId,
      itemCondition: form.itemCondition,
      tradeLocation: form.tradeLocation,
      imageUrls: imageUrls.value
    })
    ElMessage.success('发布成功，等待管理员审核后展示')
    // 4. 回到首页
    router.push('/')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formRef.value.resetFields()
  imageUrls.value = []
  form.description = ''
  form.tradeLocation = ''
  form.originalPrice = null
}

const loadCategories = async () => {
  categories.value = await request.get('/category/list')
}

onMounted(loadCategories)
</script>

<style scoped>
.publish-page {
  max-width: 820px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.card-title {
  font-weight: 700;
  font-size: 17px;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.upload-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
}
.upload-tip {
  color: #909399;
  font-size: 12px;
}
.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 12px;
}
.image-item {
  position: relative;
  width: 110px;
  height: 110px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.image-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.cover-tag {
  position: absolute;
  left: 4px;
  bottom: 4px;
}
.remove-icon {
  position: absolute;
  right: 4px;
  top: 4px;
  color: #fff;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
}
</style>
