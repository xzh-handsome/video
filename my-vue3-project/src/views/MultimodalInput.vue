<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { aiApi, uploadApi } from '../api'

const textInput = ref('')
const imageDesc = ref('')
const audioDesc = ref('')
const analysis = ref('')
const loading = ref(false)
const uploadedImages = ref([])

const modalities = [
  { key: 'text', label: '文本模态', placeholder: '输入剧情脚本、口播文案、场景描述、关键词...' },
  { key: 'image', label: '图像模态', placeholder: '描述参考图风格、构图、色调，或上传图片' },
  { key: 'audio', label: '音频模态', placeholder: '描述音频情绪、BPM、语音内容...' }
]

async function handleUpload(options) {
  try {
    const res = await uploadApi.image(options.file)
    uploadedImages.value.push(res.url)
    imageDesc.value += (imageDesc.value ? '\n' : '') + '已上传图片: ' + res.url
    ElMessage.success('图片上传成功')
    options.onSuccess(res)
  } catch (e) {
    ElMessage.error(e.message)
    options.onError(e)
  }
}

async function analyze() {
  if (!textInput.value && !imageDesc.value && !audioDesc.value) {
    ElMessage.warning('请至少输入一种模态数据')
    return
  }
  loading.value = true
  try {
    const res = await aiApi.analyzeMultimodal({
      textInput: textInput.value,
      imageDesc: imageDesc.value,
      audioDesc: audioDesc.value
    })
    analysis.value = res.analysis
    ElMessage.success('多模态融合分析完成')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <div class="page-title">多模态输入融合层</div>
    <div class="page-desc">接收、解析、融合文本、图像、音频等多维度模态数据，完成特征提取与语义对齐</div>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h4 style="margin-bottom: 16px">文本模态</h4>
          <el-input v-model="textInput" type="textarea" :rows="6"
            placeholder="剧情脚本、口播文案、关键词、场景描述、台词..." />
        </div>
        <div class="page-card">
          <h4 style="margin-bottom: 16px">图像模态</h4>
          <el-upload drag :http-request="handleUpload" accept="image/*" :show-file-list="false">
            <el-icon :size="40"><Upload /></el-icon>
            <div>拖拽或点击上传参考图</div>
          </el-upload>
          <el-input v-model="imageDesc" type="textarea" :rows="3" style="margin-top: 12px"
            placeholder="描述参考图风格、构图、色调..." />
          <div v-if="uploadedImages.length" style="margin-top: 8px">
            <el-tag v-for="url in uploadedImages" :key="url" size="small" style="margin-right: 6px">{{ url }}</el-tag>
          </div>
        </div>
        <div class="page-card">
          <h4 style="margin-bottom: 16px">音频模态</h4>
          <el-input v-model="audioDesc" type="textarea" :rows="4"
            placeholder="描述音频情绪、BPM、语音内容，支持语音转文字描述..." />
        </div>
        <el-button type="primary" size="large" :loading="loading" @click="analyze">
          AI 多模态融合分析
        </el-button>
      </el-col>
      <el-col :span="12">
        <div class="page-card" style="min-height: 500px">
          <h4 style="margin-bottom: 16px">融合分析结果 (Doubao-Seed-2.0-Code)</h4>
          <div v-if="analysis" class="markdown-body">{{ analysis }}</div>
          <el-empty v-else description="输入多模态数据后点击分析" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>
