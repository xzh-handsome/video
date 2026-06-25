<script setup>
import { ref, onMounted } from 'vue'
import { materialApi } from '../api'

const materials = ref([])
const category = ref('all')
const loading = ref(false)

const categories = [
  { value: 'all', label: '全部' },
  { value: 'background', label: '背景图' },
  { value: 'music', label: '背景音乐' },
  { value: 'sfx', label: '音效' },
  { value: 'avatar', label: '数字人' },
  { value: 'template', label: '视频模板' },
  { value: 'filter', label: '滤镜特效' },
  { value: 'style-model', label: '风格模型' },
  { value: 'sticker', label: '动态贴纸' },
  { value: 'font', label: '艺术字体' }
]

async function loadMaterials() {
  loading.value = true
  try {
    materials.value = await materialApi.list(category.value === 'all' ? null : category.value)
  } finally {
    loading.value = false
  }
}

onMounted(loadMaterials)
</script>

<template>
  <div>
    <div class="page-title">素材库与资源中台</div>
    <div class="page-desc">整合背景、音乐、数字人、模板、风格模型等全品类视频制作资源</div>

    <div class="page-card">
      <el-radio-group v-model="category" @change="loadMaterials" style="margin-bottom: 20px">
        <el-radio-button v-for="c in categories" :key="c.value" :value="c.value">
          {{ c.label }}
        </el-radio-button>
      </el-radio-group>

      <el-row :gutter="16" v-loading="loading">
        <el-col :span="6" v-for="m in materials" :key="m.id" style="margin-bottom: 16px">
          <el-card shadow="hover" class="material-card">
            <div class="material-icon">
              <el-icon :size="32" color="#667eea">
                <Picture v-if="m.type === 'image'" />
                <Headset v-else-if="m.type === 'audio'" />
                <VideoCamera v-else-if="m.type === 'video'" />
                <MagicStick v-else />
              </el-icon>
            </div>
            <div class="material-name">{{ m.name }}</div>
            <div class="material-desc">{{ m.description }}</div>
            <el-tag size="small" style="margin-top: 8px">{{ m.style }}</el-tag>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<style scoped>
.material-card { background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.06); }
.material-card :deep(.el-card__body) { text-align: center; }
.material-icon { margin-bottom: 10px; }
.material-name { font-size: 15px; font-weight: 600; color: #e8eaed; }
.material-desc { font-size: 12px; color: #9aa0a6; margin-top: 6px; line-height: 1.4; }
</style>
