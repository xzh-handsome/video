<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { aiApi, taskApi, uploadApi } from '../api'

const router = useRouter()
const step = ref(0)
const loading = ref(false)

const form = ref({
  title: '',
  type: 'text-to-video',
  topic: '',
  script: '',
  style: '写实',
  aspectRatio: '16:9',
  resolution: '1080P',
  duration: 60,
  imageUrls: []
})

const types = [
  { value: 'text-to-video', label: '文生视频' },
  { value: 'image-to-video', label: '图生视频' },
  { value: 'multi-image', label: '多图成片' },
  { value: 'avatar', label: '虚拟人视频' },
  { value: 'scene', label: '场景背景生成' }
]

const styles = ['写实', '动漫', '水墨', '赛博朋克', '电影质感', '短剧风', '纪录片风', '复古胶片']

const storyboard = ref('')

async function generateScript() {
  if (!form.value.topic) {
    ElMessage.warning('请输入视频主题')
    return
  }
  loading.value = true
  try {
    const res = await aiApi.generateScript({
      topic: form.value.topic,
      style: form.value.style,
      duration: form.value.duration,
      aspectRatio: form.value.aspectRatio,
      extraRequirements: ''
    })
    form.value.script = res.script
    form.value.title = form.value.title || form.value.topic
    step.value = 1
    ElMessage.success('脚本生成成功')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function generateStoryboard() {
  if (!form.value.script) return
  loading.value = true
  try {
    const res = await aiApi.splitStoryboard(form.value.script, form.value.style)
    storyboard.value = res.storyboard
    step.value = 2
    ElMessage.success('分镜生成成功')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function handleUpload(options) {
  try {
    const res = await uploadApi.image(options.file)
    form.value.imageUrls.push(res.url)
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  }
}

async function submitGenerate() {
  loading.value = true
  try {
    const task = await taskApi.create({ ...form.value })
    ElMessage.success('视频生成任务已提交')
    router.push('/tasks')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <div class="page-title">AI视频智能生成</div>
    <div class="page-desc">基于多模态融合数据，通过 Doubao-Seed-2.0-Code 自动完成脚本创作、分镜编排与视频生成</div>

    <el-steps :active="step" finish-status="success" style="margin-bottom: 24px">
      <el-step title="配置参数" />
      <el-step title="AI脚本" />
      <el-step title="分镜编排" />
      <el-step title="提交生成" />
    </el-steps>

    <div class="page-card" v-show="step === 0">
      <el-form label-width="100px">
        <el-form-item label="生成类型">
          <el-radio-group v-model="form.type">
            <el-radio v-for="t in types" :key="t.value" :value="t.value">{{ t.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="视频主题">
          <el-input v-model="form.topic" placeholder="输入视频主题或创意描述" />
        </el-form-item>
        <el-form-item label="视频风格">
          <el-select v-model="form.style">
            <el-option v-for="s in styles" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="画幅">
              <el-select v-model="form.aspectRatio">
                <el-option label="16:9 横屏" value="16:9" />
                <el-option label="9:16 竖屏" value="9:16" />
                <el-option label="1:1 方形" value="1:1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分辨率">
              <el-select v-model="form.resolution">
                <el-option label="720P" value="720P" />
                <el-option label="1080P" value="1080P" />
                <el-option label="2K" value="2K" />
                <el-option label="4K" value="4K" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="时长(秒)">
              <el-input-number v-model="form.duration" :min="15" :max="300" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="参考图片" v-if="form.type !== 'text-to-video'">
          <el-upload :http-request="handleUpload" accept="image/*" list-type="picture-card">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="generateScript">AI 生成脚本</el-button>
      </el-form>
    </div>

    <div class="page-card" v-show="step >= 1">
      <h4>视频脚本</h4>
      <el-input v-model="form.script" type="textarea" :rows="10" style="margin: 12px 0" />
      <el-button v-if="step === 1" type="primary" :loading="loading" @click="generateStoryboard">
        生成分镜脚本
      </el-button>
    </div>

    <div class="page-card" v-show="step >= 2">
      <h4>分镜编排</h4>
      <div class="markdown-body" style="margin: 12px 0">{{ storyboard }}</div>
      <el-button type="primary" size="large" :loading="loading" @click="submitGenerate">
        提交视频生成任务
      </el-button>
    </div>
  </div>
</template>
